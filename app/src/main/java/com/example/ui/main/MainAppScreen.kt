package com.example.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdSdkStatus
import com.example.data.RemoteAppConfig
import com.example.data.UserProfile
import com.example.data.VideoDownloadEntity

private data class MainTabSpec(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    profile: UserProfile?,
    downloads: List<VideoDownloadEntity>,
    remoteConfig: RemoteAppConfig,
    remoteConfigSource: String,
    isUsingLocalOverride: Boolean,
    isSaving: Boolean,
    isSyncingConfig: Boolean,
    isDefaultLauncher: Boolean,
    isNotificationGranted: Boolean,
    fcmToken: String?,
    subscribedFcmTopic: String?,
    adSdkStatus: AdSdkStatus,
    snackbarHostState: SnackbarHostState,
    onStartDownload: (url: String, quality: String, category: String) -> Unit,
    onMarkDownloadCompleted: (Long) -> Unit,
    onDeleteDownload: (Long) -> Unit,
    onOpenChromeTab: (String) -> Unit,
    onRequestHomeLauncher: () -> Unit,
    onRearmLauncherPrompt: () -> Unit,
    onRequestFcmPermission: () -> Unit,
    onRearmFcmPrompt: () -> Unit,
    onRefreshRemoteConfig: () -> Unit,
    onSavePreviewConfig: (RemoteAppConfig) -> Unit,
    onClearPreviewConfig: () -> Unit,
    onPreviewAppOpenAd: () -> Unit,
    onPreviewInterstitialAd: () -> Unit,
    onNotifyUser: (String) -> Unit,
    onRerunOnboarding: () -> Unit
) {
    val tabs = listOf(
        MainTabSpec(R.string.nav_home, Icons.Rounded.Download, Icons.Outlined.Download, "tab_downloader"),
        MainTabSpec(R.string.nav_vault, Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary, "tab_vault"),
        MainTabSpec(R.string.nav_settings, Icons.Rounded.CloudSync, Icons.Outlined.CloudSync, "tab_remote_config")
    )

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_logo),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val selected = selectedTab == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.titleRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val selected = selectedTab == index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                    ) {
                        when (selectedTab) {
                            0 -> DownloaderHomeTab(
                                profile = profile,
                                remoteConfig = remoteConfig,
                                isSaving = isSaving,
                                isDefaultLauncher = isDefaultLauncher,
                                onStartDownload = onStartDownload,
                                onOpenChromeTab = onOpenChromeTab,
                                onRequestHomeLauncher = onRequestHomeLauncher,
                                onOpenVault = { selectedTab = 1 }
                            )

                            1 -> VaultTab(
                                downloads = downloads,
                                remoteConfig = remoteConfig,
                                onOpenUrlInChrome = onOpenChromeTab,
                                onMarkCompleted = onMarkDownloadCompleted,
                                onDeleteDownload = onDeleteDownload
                            )

                            else -> SettingsRemoteConfigTab(
                                profile = profile,
                                remoteConfig = remoteConfig,
                                remoteConfigSource = remoteConfigSource,
                                isUsingLocalOverride = isUsingLocalOverride,
                                isSyncingConfig = isSyncingConfig,
                                isDefaultLauncher = isDefaultLauncher,
                                isNotificationGranted = isNotificationGranted,
                                fcmToken = fcmToken,
                                subscribedFcmTopic = subscribedFcmTopic,
                                adSdkStatus = adSdkStatus,
                                onRefreshRemoteConfig = onRefreshRemoteConfig,
                                onSavePreviewConfig = onSavePreviewConfig,
                                onClearPreviewConfig = onClearPreviewConfig,
                                onPreviewAppOpenAd = onPreviewAppOpenAd,
                                onPreviewInterstitialAd = onPreviewInterstitialAd,
                                onRequestHomeLauncher = onRequestHomeLauncher,
                                onRearmLauncherPrompt = onRearmLauncherPrompt,
                                onRequestFcmPermission = onRequestFcmPermission,
                                onRearmFcmPrompt = onRearmFcmPrompt,
                                onNotifyUser = onNotifyUser,
                                onRerunOnboarding = onRerunOnboarding,
                                onOpenChromeTab = onOpenChromeTab
                            )
                        }
                    }
                }
            }
        }
    }
}
