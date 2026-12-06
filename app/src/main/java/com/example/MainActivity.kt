package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LocalDownloadRepository
import com.example.data.LocalPreferencesStore
import com.example.data.RemoteConfigManager
import com.example.data.VidPulseDatabase
import com.example.fcm.FcmManager
import com.example.ui.components.FcmPromptDialog
import com.example.ui.components.HomeLauncherPromptDialog
import com.example.ui.main.MainAppScreen
import com.example.ui.onboarding.OnboardingFlowScreen
import com.example.ui.theme.VidPulseTheme
import com.example.util.ChromeTabLauncher
import com.example.util.HomeLauncherHelper
import com.example.viewmodel.VidPulseViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var pendingFcmUrl by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FcmManager.ensureNotificationChannel(this)
        FcmManager.refreshToken()
        extractFcmUrl(intent)

        setContent {
            VidPulseTheme {
                VidPulseApp(
                    pendingFcmUrl = pendingFcmUrl,
                    onConsumeFcmUrl = { pendingFcmUrl = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractFcmUrl(intent)
    }

    private fun extractFcmUrl(intent: Intent?) {
        val url = intent?.getStringExtra(FcmManager.EXTRA_FCM_URL)?.trim()
        if (!url.isNullOrBlank()) {
            pendingFcmUrl = url
            intent.removeExtra(FcmManager.EXTRA_FCM_URL)
        }
    }
}

@Composable
private fun VidPulseApp(
    pendingFcmUrl: String?,
    onConsumeFcmUrl: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val adsController = remember(context) {
        (context.applicationContext as VidPulseApplication).adsController
    }
    val scope = rememberCoroutineScope()

    val viewModel: VidPulseViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = VidPulseDatabase.getInstance(app)
                VidPulseViewModel(
                    downloadRepository = LocalDownloadRepository(db.downloadDao()),
                    remoteConfigManager = RemoteConfigManager(),
                    localPrefs = LocalPreferencesStore(app)
                )
            }
        }
    )

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val remoteConfig by viewModel.activeRemoteConfig.collectAsStateWithLifecycle()
    val remoteConfigSource by viewModel.remoteConfigSource.collectAsStateWithLifecycle()
    val isUsingLocalOverride by viewModel.isUsingLocalOverride.collectAsStateWithLifecycle()
    val onboardingStep by viewModel.onboardingStep.collectAsStateWithLifecycle()
    val onboardingDraft by viewModel.onboardingDraft.collectAsStateWithLifecycle()
    val forceShowOnboarding by viewModel.forceShowOnboarding.collectAsStateWithLifecycle()
    val onboardingCompletedThisSession by viewModel.onboardingCompletedThisSession.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val isSyncingConfig by viewModel.isSyncingConfig.collectAsStateWithLifecycle()
    val launcherPromptHandled by viewModel.launcherPromptHandledLocally.collectAsStateWithLifecycle()
    val launcherPromptLastLaunch by viewModel.launcherPromptLastLaunch.collectAsStateWithLifecycle()
    val launcherPromptDismissedThisSession by viewModel.launcherPromptDismissedThisSession.collectAsStateWithLifecycle()
    val sessionLaunchNumber by viewModel.sessionLaunchNumber.collectAsStateWithLifecycle()
    val fcmPromptHandled by viewModel.fcmPromptHandledLocally.collectAsStateWithLifecycle()
    val fcmPromptDismissedThisSession by viewModel.fcmPromptDismissedThisSession.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val adSdkStatus by adsController.status.collectAsStateWithLifecycle()
    val fcmToken by FcmManager.fcmToken.collectAsStateWithLifecycle()
    val subscribedFcmTopic by FcmManager.subscribedTopic.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var isDefaultLauncher by remember { mutableStateOf(HomeLauncherHelper.isDefaultHomeLauncher(context)) }
    var isNotificationGranted by remember { mutableStateOf(FcmManager.isNotificationPermissionGranted(context)) }
    var coldStartAppOpenShown by rememberSaveable { mutableStateOf(false) }

    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultLauncher = HomeLauncherHelper.isDefaultHomeLauncher(context)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isNotificationGranted = granted || FcmManager.isNotificationPermissionGranted(context)
        if (isNotificationGranted) {
            FcmManager.refreshToken()
            FcmManager.subscribeToTopic(remoteConfig.fcmTopic)
            viewModel.showSnackbar("Firebase notifications enabled!")
        } else {
            viewModel.showSnackbar("Notification permission not granted")
        }
    }

    val openChromeTab: (String) -> Unit = { url ->
        ChromeTabLauncher.openUrl(context, url)
    }

    // Handle FCM deep-link URL when user taps a push notification containing a "url" data payload
    LaunchedEffect(pendingFcmUrl) {
        if (!pendingFcmUrl.isNullOrBlank()) {
            openChromeTab(pendingFcmUrl)
            onConsumeFcmUrl()
        }
    }

    // Keep Google Mobile Ads SDK preloaded with the latest active Remote Config
    LaunchedEffect(remoteConfig) {
        adsController.updateConfig(remoteConfig)
    }

    // Auto-subscribe to Remote Config FCM topic when notification permission is granted
    LaunchedEffect(remoteConfig.fcmTopic, isNotificationGranted) {
        if (isNotificationGranted && remoteConfig.fcmTopic.isNotBlank()) {
            FcmManager.subscribeToTopic(remoteConfig.fcmTopic)
            FcmManager.refreshToken()
        }
    }

    // Show Cold-Start App Open Ad once when ready if enabled remotely
    LaunchedEffect(adSdkStatus.appOpenReady, remoteConfig.isAppOpenActive) {
        if (!coldStartAppOpenShown &&
            adSdkStatus.appOpenReady &&
            remoteConfig.isAppOpenActive &&
            activity != null
        ) {
            coldStartAppOpenShown = true
            adsController.showAppOpenAdIfAvailable(activity, remoteConfig)
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val requestFcmPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isNotificationGranted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            isNotificationGranted = FcmManager.isNotificationPermissionGranted(context)
            FcmManager.refreshToken()
            FcmManager.subscribeToTopic(remoteConfig.fcmTopic)
            viewModel.showSnackbar("Firebase notifications active on topic ${remoteConfig.fcmTopic}")
        }
    }

    val handleOnboardingContinue: (Boolean) -> Unit = { isLastStep ->
        val clickCount = viewModel.incrementContinueClickCount()
        val maxSteps = remoteConfig.onboardingStepCount.coerceIn(1, VidPulseViewModel.TOTAL_ONBOARDING_STEPS)

        val proceedAndOpenLink: () -> Unit = {
            if (isLastStep) {
                viewModel.completeOnboarding()
            } else {
                viewModel.nextOnboardingStep(maxSteps = maxSteps)
            }
            if (remoteConfig.shouldOpenContinueLinkOnClick(clickCount)) {
                openChromeTab(remoteConfig.continueButtonUrl)
            }
        }

        val interval = remoteConfig.interstitialStepInterval.coerceAtLeast(1)
        val shouldTriggerInterstitial = remoteConfig.isInterstitialActive &&
            (onboardingStep % interval == 0 || isLastStep)

        if (shouldTriggerInterstitial && activity != null) {
            adsController.showInterstitialIfAvailable(
                activity = activity,
                config = remoteConfig,
                onComplete = proceedAndOpenLink
            )
        } else {
            proceedAndOpenLink()
        }
    }

    val previewAppOpenAd: () -> Unit = {
        if (!remoteConfig.isAppOpenActive) {
            scope.launch {
                snackbarHostState.showSnackbar("App Open Ad is disabled in Remote Config.")
            }
        } else if (activity != null) {
            val shown = adsController.showAppOpenAdIfAvailable(
                activity = activity,
                config = remoteConfig,
                ignoreCooldown = true
            )
            if (!shown) {
                scope.launch {
                    snackbarHostState.showSnackbar("App Open Ad loading (${adSdkStatus.lastAppOpenMessage}).")
                }
            }
        }
    }

    val previewInterstitialAd: () -> Unit = {
        if (!remoteConfig.isInterstitialActive) {
            scope.launch {
                snackbarHostState.showSnackbar("Interstitial Ad is disabled in Remote Config.")
            }
        } else if (activity != null) {
            val shown = adsController.showInterstitialIfAvailable(
                activity = activity,
                config = remoteConfig,
                ignoreCooldown = true
            ) {}
            if (!shown) {
                scope.launch {
                    snackbarHostState.showSnackbar("Interstitial Ad loading (${adSdkStatus.lastInterstitialMessage}).")
                }
            }
        }
    }

    val requestHomeLauncher: () -> Unit = {
        val intent = HomeLauncherHelper.createSetHomeLauncherIntent(context)
        try {
            homeRoleLauncher.launch(intent)
        } catch (_: Exception) {
            isDefaultLauncher = HomeLauncherHelper.isDefaultHomeLauncher(context)
        }
    }

    val shouldShowLauncherPrompt = viewModel.shouldShowHomeLauncherPrompt(
        config = remoteConfig,
        isDefaultLauncher = isDefaultLauncher,
        handledOnce = launcherPromptHandled,
        lastPromptLaunch = launcherPromptLastLaunch,
        currentLaunch = sessionLaunchNumber,
        dismissedThisSession = launcherPromptDismissedThisSession
    )

    val shouldShowFcmPrompt = !shouldShowLauncherPrompt &&
        remoteConfig.fcmPromptEnabled &&
        !fcmPromptHandled &&
        !fcmPromptDismissedThisSession &&
        !isNotificationGranted

    val loadedProfile = profile
    if (loadedProfile == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else {
        val needsOnboarding = viewModel.shouldShowOnboardingFlow(
            profile = loadedProfile,
            config = remoteConfig,
            forceShow = forceShowOnboarding,
            completedThisSession = onboardingCompletedThisSession
        )
        if (needsOnboarding) {
            OnboardingFlowScreen(
                currentStep = onboardingStep,
                draft = onboardingDraft,
                remoteConfig = remoteConfig,
                isSaving = isSaving,
                onUpdateDraft = viewModel::updateDraft,
                onNextStep = { handleOnboardingContinue(false) },
                onPreviousStep = viewModel::previousOnboardingStep,
                onComplete = { handleOnboardingContinue(true) },
                onOpenRemoteUrl = openChromeTab
            )
        } else {
            MainAppScreen(
                profile = loadedProfile,
                downloads = downloads,
                remoteConfig = remoteConfig,
                remoteConfigSource = remoteConfigSource,
                isUsingLocalOverride = isUsingLocalOverride,
                isSaving = isSaving,
                isSyncingConfig = isSyncingConfig,
                isDefaultLauncher = isDefaultLauncher,
                isNotificationGranted = isNotificationGranted,
                fcmToken = fcmToken,
                subscribedFcmTopic = subscribedFcmTopic,
                adSdkStatus = adSdkStatus,
                snackbarHostState = snackbarHostState,
                onStartDownload = { url, quality, category ->
                    viewModel.enqueueVideoDownload(context, url, quality, category)
                },
                onMarkDownloadCompleted = viewModel::markDownloadCompleted,
                onDeleteDownload = viewModel::deleteDownload,
                onOpenChromeTab = openChromeTab,
                onRequestHomeLauncher = requestHomeLauncher,
                onRearmLauncherPrompt = viewModel::resetLauncherPromptForTesting,
                onRequestFcmPermission = requestFcmPermission,
                onRearmFcmPrompt = viewModel::resetFcmPromptForTesting,
                onRefreshRemoteConfig = { viewModel.refreshRemoteConfig(silent = false) },
                onSavePreviewConfig = viewModel::saveLocalPreviewConfig,
                onClearPreviewConfig = viewModel::clearLocalPreviewConfig,
                onPreviewAppOpenAd = previewAppOpenAd,
                onPreviewInterstitialAd = previewInterstitialAd,
                onNotifyUser = viewModel::showSnackbar,
                onRerunOnboarding = viewModel::restartOnboarding
            )
        }
    }

    if (shouldShowLauncherPrompt) {
        HomeLauncherPromptDialog(
            onSetAsLauncher = {
                viewModel.markLauncherPromptHandled()
                requestHomeLauncher()
            },
            onDismiss = {
                viewModel.markLauncherPromptHandled()
            }
        )
    } else if (shouldShowFcmPrompt) {
        FcmPromptDialog(
            title = remoteConfig.fcmPromptTitle,
            message = remoteConfig.fcmPromptMessage,
            onAllowNotifications = {
                viewModel.markFcmPromptHandled()
                requestFcmPermission()
            },
            onDismiss = {
                viewModel.markFcmPromptHandled()
            }
        )
    }
}
