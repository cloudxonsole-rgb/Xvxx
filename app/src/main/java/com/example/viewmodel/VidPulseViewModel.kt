package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DownloadStatus
import com.example.data.LocalDownloadRepository
import com.example.data.LocalPreferencesStore
import com.example.data.OnboardingDraft
import com.example.data.RemoteAppConfig
import com.example.data.RemoteConfigManager
import com.example.data.UserProfile
import com.example.data.VideoDownloadEntity
import com.example.util.VideoDownloadHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VidPulseViewModel(
    private val downloadRepository: LocalDownloadRepository,
    private val remoteConfigManager: RemoteConfigManager,
    private val localPrefs: LocalPreferencesStore
) : ViewModel() {

    private var _draftInitialized = false
    private val _onboardingDraft = MutableStateFlow(OnboardingDraft())
    val onboardingDraft: StateFlow<OnboardingDraft> = _onboardingDraft.asStateFlow()

    val userProfile: StateFlow<UserProfile?> = localPrefs.userProfile
        .onEach { profile ->
            if (!_draftInitialized) {
                _onboardingDraft.value = OnboardingDraft.fromProfile(profile)
                _draftInitialized = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val downloads: StateFlow<List<VideoDownloadEntity>> = downloadRepository.allDownloads
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val activeRemoteConfig: StateFlow<RemoteAppConfig> = combine(
        remoteConfigManager.config,
        localPrefs.localConfigOverride
    ) { rcConfig, localOverride ->
        localOverride ?: rcConfig
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RemoteAppConfig.Defaults
    )

    val isUsingLocalOverride: StateFlow<Boolean> = localPrefs.localConfigOverride
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = false
        )

    val remoteConfigSource: StateFlow<String> = combine(
        isUsingLocalOverride,
        remoteConfigManager.lastSyncStatus
    ) { overridden, syncStatus ->
        if (overridden) "Local Test Override (Firebase Ready)" else "Firebase · $syncStatus"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = "Firebase Remote Config"
    )

    val appLaunchCount: StateFlow<Int> = localPrefs.appLaunchCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = 0
        )

    val launcherPromptHandledLocally: StateFlow<Boolean> = localPrefs.launcherPromptHandled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = true
        )

    val launcherPromptLastLaunch: StateFlow<Int> = localPrefs.launcherPromptLastLaunch
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = 0
        )

    val fcmPromptHandledLocally: StateFlow<Boolean> = localPrefs.fcmPromptHandled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = true
        )

    private val _sessionLaunchNumber = MutableStateFlow(0)
    val sessionLaunchNumber: StateFlow<Int> = _sessionLaunchNumber.asStateFlow()

    private val _launcherPromptDismissedThisSession = MutableStateFlow(false)
    val launcherPromptDismissedThisSession: StateFlow<Boolean> = _launcherPromptDismissedThisSession.asStateFlow()

    private val _fcmPromptDismissedThisSession = MutableStateFlow(false)
    val fcmPromptDismissedThisSession: StateFlow<Boolean> = _fcmPromptDismissedThisSession.asStateFlow()

    private val _onboardingCompletedThisSession = MutableStateFlow(false)
    val onboardingCompletedThisSession: StateFlow<Boolean> = _onboardingCompletedThisSession.asStateFlow()

    private val _onboardingStep = MutableStateFlow(1)
    val onboardingStep: StateFlow<Int> = _onboardingStep.asStateFlow()

    private val _continueClickCount = MutableStateFlow(0)

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _isSyncingConfig = MutableStateFlow(false)
    val isSyncingConfig: StateFlow<Boolean> = _isSyncingConfig.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _forceShowOnboarding = MutableStateFlow(false)
    val forceShowOnboarding: StateFlow<Boolean> = _forceShowOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            _sessionLaunchNumber.value = localPrefs.incrementLaunchCount()
        }
        refreshRemoteConfig(silent = true)
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun incrementContinueClickCount(): Int {
        val next = _continueClickCount.value + 1
        _continueClickCount.value = next
        return next
    }

    fun refreshRemoteConfig(silent: Boolean = false) {
        viewModelScope.launch {
            _isSyncingConfig.value = true
            val result = remoteConfigManager.fetchAndActivate()
            _isSyncingConfig.value = false
            if (!silent) {
                _snackbarMessage.value = if (result.isSuccess) {
                    "Firebase Remote Config synced live!"
                } else {
                    "Using cached Firebase Remote Config values"
                }
            }
        }
    }

    fun saveLocalPreviewConfig(config: RemoteAppConfig) {
        viewModelScope.launch {
            localPrefs.saveLocalConfigOverride(config)
            _snackbarMessage.value = "Preview config applied live!"
        }
    }

    fun clearLocalPreviewConfig() {
        viewModelScope.launch {
            localPrefs.clearLocalConfigOverride()
            refreshRemoteConfig(silent = true)
            _snackbarMessage.value = "Restored Firebase Remote Config values"
        }
    }

    fun updateDraft(transform: (OnboardingDraft) -> OnboardingDraft) {
        _onboardingDraft.value = transform(_onboardingDraft.value)
    }

    fun nextOnboardingStep(maxSteps: Int = TOTAL_ONBOARDING_STEPS) {
        val safeMax = maxSteps.coerceIn(1, TOTAL_ONBOARDING_STEPS)
        if (_onboardingStep.value < safeMax) {
            _onboardingStep.value += 1
        }
    }

    fun previousOnboardingStep() {
        if (_onboardingStep.value > 1) {
            _onboardingStep.value -= 1
        }
    }

    fun restartOnboarding() {
        _onboardingStep.value = 1
        _onboardingCompletedThisSession.value = false
        _forceShowOnboarding.value = true
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            _isSaving.value = true
            localPrefs.saveUserProfile(
                _onboardingDraft.value.toUserProfile(
                    onboardingCompleted = true,
                    completedAtMillis = System.currentTimeMillis()
                )
            )
            _isSaving.value = false
            _onboardingCompletedThisSession.value = true
            _forceShowOnboarding.value = false
            _snackbarMessage.value = "Your Xvx Xi Video Downloader setup is ready!"
        }
    }

    fun markLauncherPromptHandled() {
        _launcherPromptDismissedThisSession.value = true
        viewModelScope.launch {
            val launch = _sessionLaunchNumber.value.coerceAtLeast(appLaunchCount.value)
            localPrefs.setLauncherPromptHandled(handled = true, launchNumber = launch)
        }
    }

    fun resetLauncherPromptForTesting() {
        _launcherPromptDismissedThisSession.value = false
        viewModelScope.launch {
            localPrefs.setLauncherPromptHandled(handled = false, launchNumber = 0)
            _snackbarMessage.value = "Home launcher prompt ready to show"
        }
    }

    fun markFcmPromptHandled() {
        _fcmPromptDismissedThisSession.value = true
        viewModelScope.launch {
            localPrefs.setFcmPromptHandled(true)
        }
    }

    fun resetFcmPromptForTesting() {
        _fcmPromptDismissedThisSession.value = false
        viewModelScope.launch {
            localPrefs.setFcmPromptHandled(false)
            _snackbarMessage.value = "FCM notification prompt ready to show"
        }
    }

    fun shouldShowOnboardingFlow(
        profile: UserProfile,
        config: RemoteAppConfig,
        forceShow: Boolean,
        completedThisSession: Boolean
    ): Boolean {
        if (forceShow) return true
        if (!config.onboardingEnabled) return false
        if (completedThisSession) return false
        if (!profile.onboardingCompleted) return true

        return when (config.onboardingFrequencyMode.lowercase()) {
            "every_launch" -> true
            "daily" -> {
                val elapsed = System.currentTimeMillis() - profile.onboardingCompletedAtMillis
                elapsed >= ONE_DAY_MILLIS
            }
            else -> false
        }
    }

    fun shouldShowHomeLauncherPrompt(
        config: RemoteAppConfig,
        isDefaultLauncher: Boolean,
        handledOnce: Boolean,
        lastPromptLaunch: Int,
        currentLaunch: Int,
        dismissedThisSession: Boolean
    ): Boolean {
        if (!config.homeLauncherPromptEnabled || isDefaultLauncher || dismissedThisSession) {
            return false
        }
        val freq = config.homeLauncherPromptFrequency
        if (freq <= 0) {
            return !handledOnce
        }
        if (lastPromptLaunch <= 0) return true
        val effectiveLaunch = currentLaunch.coerceAtLeast(1)
        return (effectiveLaunch - lastPromptLaunch) >= freq
    }

    fun enqueueVideoDownload(
        context: Context,
        rawUrl: String,
        quality: String,
        category: String
    ) {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            _snackbarMessage.value = "Please paste a video URL first"
            return
        }
        val wifiOnly = userProfile.value?.networkPreference?.contains("Wi-Fi Only", ignoreCase = true) == true
        val enqueue = VideoDownloadHelper.enqueueDownload(
            context = context,
            rawUrl = trimmed,
            quality = quality,
            wifiOnly = wifiOnly
        )
        val cleanUrl = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }

        viewModelScope.launch {
            _isSaving.value = true
            downloadRepository.insert(
                VideoDownloadEntity(
                    title = enqueue.derivedTitle,
                    sourceUrl = cleanUrl,
                    quality = quality,
                    format = enqueue.format,
                    category = category,
                    status = if (enqueue.enqueuedInSystem) DownloadStatus.DOWNLOADING.name else DownloadStatus.QUEUED.name,
                    fileSizeMb = enqueue.estimatedSizeMb,
                    systemDownloadId = enqueue.downloadId
                )
            )
            _isSaving.value = false
            _snackbarMessage.value = if (enqueue.enqueuedInSystem) {
                "Downloading to Downloads"
            } else {
                "Saved to your Video Vault"
            }
        }
    }

    fun markDownloadCompleted(downloadId: Long) {
        viewModelScope.launch {
            downloadRepository.updateStatus(downloadId, DownloadStatus.COMPLETED)
        }
    }

    fun deleteDownload(downloadId: Long) {
        viewModelScope.launch {
            downloadRepository.deleteById(downloadId)
            _snackbarMessage.value = "Removed from Vault"
        }
    }

    companion object {
        const val TOTAL_ONBOARDING_STEPS = 12
        private const val STOP_TIMEOUT_MILLIS = 5000L
        private const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L
    }
}
