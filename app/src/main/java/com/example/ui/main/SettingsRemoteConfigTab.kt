package com.example.ui.main

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdSdkStatus
import com.example.data.RemoteAppConfig
import com.example.data.UserProfile
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.WarmAmber

@Composable
fun SettingsRemoteConfigTab(
    profile: UserProfile?,
    remoteConfig: RemoteAppConfig,
    remoteConfigSource: String,
    isUsingLocalOverride: Boolean,
    isSyncingConfig: Boolean,
    isDefaultLauncher: Boolean,
    isNotificationGranted: Boolean,
    fcmToken: String?,
    subscribedFcmTopic: String?,
    adSdkStatus: AdSdkStatus,
    onRefreshRemoteConfig: () -> Unit,
    onSavePreviewConfig: (RemoteAppConfig) -> Unit,
    onClearPreviewConfig: () -> Unit,
    onPreviewAppOpenAd: () -> Unit,
    onPreviewInterstitialAd: () -> Unit,
    onRequestHomeLauncher: () -> Unit,
    onRearmLauncherPrompt: () -> Unit,
    onRequestFcmPermission: () -> Unit,
    onRearmFcmPrompt: () -> Unit,
    onNotifyUser: (String) -> Unit,
    onRerunOnboarding: () -> Unit,
    onOpenChromeTab: (String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var showEditConfigDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Firebase Remote Config & FCM",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = remoteConfigSource,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // FCM Cloud Messaging Status Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Firebase Cloud Messaging",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = (if (isNotificationGranted) EmeraldSuccess else WarmAmber).copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isNotificationGranted) "GRANTED" else "PROMPT",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNotificationGranted) EmeraldSuccess else WarmAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    ConfigKeyValueRow(
                        keyName = "FCM Prompt / Topic",
                        value = "${if (remoteConfig.fcmPromptEnabled) "ENABLED" else "DISABLED"} · Topic: ${subscribedFcmTopic ?: remoteConfig.fcmTopic}"
                    )
                    ConfigKeyValueRow(
                        keyName = "FCM Registration Token",
                        value = fcmToken ?: "Waiting for Google Play services token..."
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRequestFcmPermission,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("request_fcm_permission_button")
                        ) {
                            Text("Allow Alerts", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onRearmFcmPrompt,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("retest_fcm_prompt_button")
                        ) {
                            Text("Re-test Prompt", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (!fcmToken.isNullOrBlank()) {
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(fcmToken))
                                onNotifyUser("FCM Token copied to clipboard")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy FCM Token for Test Push")
                        }
                    }
                }
            }
        }

        // Google Mobile Ads SDK Live Status & Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Google Mobile Ads SDK",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = (if (adSdkStatus.sdkInitialized) EmeraldSuccess else WarmAmber).copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (adSdkStatus.sdkInitialized) "SDK READY" else "INIT...",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (adSdkStatus.sdkInitialized) EmeraldSuccess else WarmAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    ConfigKeyValueRow(
                        keyName = "App Open Ad (cooldown ${remoteConfig.appOpenCooldownSeconds}s)",
                        value = "${if (remoteConfig.isAppOpenActive) "ON" else "OFF"} · ${adSdkStatus.lastAppOpenMessage}"
                    )
                    ConfigKeyValueRow(
                        keyName = "Interstitial Ad (every ${remoteConfig.interstitialStepInterval} steps · ${remoteConfig.interstitialCooldownSeconds}s cooldown)",
                        value = "${if (remoteConfig.isInterstitialActive) "ON" else "OFF"} · ${adSdkStatus.lastInterstitialMessage}"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onPreviewAppOpenAd,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("preview_app_open_ad_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("App Open", style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = onPreviewInterstitialAd,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("preview_interstitial_ad_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Interstitial", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // All 29 Live Firebase Remote Config Parameters Card + JSON Template Copy
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Remote Parameters (29 Keys)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "LIVE SYNC",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    ConfigSectionHeading("Home Launcher & Setup Frequency")
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_HOME_LAUNCHER_PROMPT_ENABLED} / ${RemoteAppConfig.KEY_HOME_LAUNCHER_PROMPT_FREQUENCY}",
                        value = "${if (remoteConfig.homeLauncherPromptEnabled) "ENABLED" else "DISABLED"} · Every ${remoteConfig.homeLauncherPromptFrequency} launch(es)"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_ONBOARDING_ENABLED} / ${RemoteAppConfig.KEY_ONBOARDING_STEP_COUNT} / ${RemoteAppConfig.KEY_ONBOARDING_FREQUENCY_MODE}",
                        value = "${if (remoteConfig.onboardingEnabled) "ON" else "OFF"} · ${remoteConfig.onboardingStepCount} screens · Mode: ${remoteConfig.onboardingFrequencyMode}"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ConfigSectionHeading("Continue Button & Chrome Links")
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_CONTINUE_BUTTON_LINK_ENABLED} / ${RemoteAppConfig.KEY_CONTINUE_LINK_FREQUENCY}",
                        value = "${if (remoteConfig.continueButtonLinkEnabled) "ON" else "OFF"} · Every ${remoteConfig.continueLinkFrequency} click(s) · ${remoteConfig.continueButtonUrl}"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_ACTION_BUTTON_URL} / ${RemoteAppConfig.KEY_ACTION_BUTTON_LABEL}",
                        value = "${remoteConfig.actionButtonLabel} -> ${remoteConfig.actionButtonUrl}"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ConfigSectionHeading("Ad Formats, Unit IDs & Frequencies")
                    ConfigKeyValueRow(
                        keyName = RemoteAppConfig.KEY_ADS_ENABLED,
                        value = if (remoteConfig.adsEnabled) "ENABLED (master ON)" else "DISABLED (all ads OFF)"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_BANNER_AD_ENABLED} / ${RemoteAppConfig.KEY_BANNER_AD_UNIT_ID}",
                        value = "${if (remoteConfig.bannerAdEnabled) "ON" else "OFF"} · ${remoteConfig.bannerAdUnitId}"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_MREC_AD_ENABLED} / ${RemoteAppConfig.KEY_MREC_AD_UNIT_ID}",
                        value = "${if (remoteConfig.mrecAdEnabled) "ON" else "OFF"} · ${remoteConfig.mrecAdUnitId}"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_NATIVE_AD_ENABLED} / ${RemoteAppConfig.KEY_NATIVE_AD_FREQUENCY} / ${RemoteAppConfig.KEY_NATIVE_AD_UNIT_ID}",
                        value = "${if (remoteConfig.nativeAdEnabled) "ON" else "OFF"} · Every ${remoteConfig.nativeAdFrequency} screen(s) · ${remoteConfig.nativeAdUnitId}"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_INTERSTITIAL_AD_ENABLED} / interval ${remoteConfig.interstitialStepInterval} / cooldown ${remoteConfig.interstitialCooldownSeconds}s",
                        value = "${if (remoteConfig.interstitialAdEnabled) "ON" else "OFF"} · ${remoteConfig.interstitialAdUnitId}"
                    )
                    ConfigKeyValueRow(
                        keyName = "${RemoteAppConfig.KEY_APP_OPEN_AD_ENABLED} / cooldown ${remoteConfig.appOpenCooldownSeconds}s",
                        value = "${if (remoteConfig.appOpenAdEnabled) "ON" else "OFF"} · ${remoteConfig.appOpenAdUnitId}"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onRefreshRemoteConfig,
                            enabled = !isSyncingConfig,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sync_remote_config_button")
                        ) {
                            if (isSyncingConfig) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = { showEditConfigDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("edit_remote_config_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Config", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(remoteConfig.toFirebaseRemoteConfigJson()))
                            onNotifyUser("Firebase Remote Config JSON template copied!")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_remote_config_json_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Copy Firebase JSON Template",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (isUsingLocalOverride) {
                        TextButton(
                            onClick = onClearPreviewConfig,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_firebase_config_button")
                        ) {
                            Text(
                                text = "Reset to Live Firebase Remote Config",
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenChromeTab(remoteConfig.continueButtonUrl) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_continue_url_chrome_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Test Continue URL in Chrome Tab",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Home Launcher Controls Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Home Launcher Settings",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (isDefaultLauncher) {
                            "Xvx Xi Video Downloader is currently set as your Android Home Launcher."
                        } else {
                            "Remote Home Launcher prompt is ${if (remoteConfig.homeLauncherPromptEnabled) "enabled (every ${remoteConfig.homeLauncherPromptFrequency} launch)" else "disabled"}."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRequestHomeLauncher,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_set_home_launcher_button")
                        ) {
                            Text("Choose Home App", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onRearmLauncherPrompt,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_rearm_prompt_button")
                        ) {
                            Text("Re-test Prompt", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Setup Flow Profile & Re-run Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Personalized Setup Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (profile != null) {
                        Text(
                            text = "Language: ${profile.language} · Country: ${profile.country}\n" +
                                "Interests: ${profile.videoCategories.joinToString(", ")}\n" +
                                "Age: ${profile.ageGroup} · Gender: ${profile.gender} · Quality: ${profile.videoQuality}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onRerunOnboarding,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rerun_onboarding_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.rerun_onboarding))
                    }
                }
            }
        }
    }

    if (showEditConfigDialog) {
        EditRemoteConfigDialog(
            initial = remoteConfig,
            onDismiss = { showEditConfigDialog = false },
            onSave = { updated ->
                onSavePreviewConfig(updated)
                showEditConfigDialog = false
            }
        )
    }
}

@Composable
private fun ConfigSectionHeading(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
private fun ConfigKeyValueRow(keyName: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = keyName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ConfigSwitchRow(
    label: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun EditRemoteConfigDialog(
    initial: RemoteAppConfig,
    onDismiss: () -> Unit,
    onSave: (RemoteAppConfig) -> Unit
) {
    var fcmEnabled by remember { mutableStateOf(initial.fcmPromptEnabled) }
    var fcmTitle by remember { mutableStateOf(initial.fcmPromptTitle) }
    var fcmMessage by remember { mutableStateOf(initial.fcmPromptMessage) }
    var fcmTopic by remember { mutableStateOf(initial.fcmTopic) }

    var launcherEnabled by remember { mutableStateOf(initial.homeLauncherPromptEnabled) }
    var launcherFrequency by remember { mutableStateOf(initial.homeLauncherPromptFrequency.toString()) }
    var onboardingEnabled by remember { mutableStateOf(initial.onboardingEnabled) }
    var onboardingStepCount by remember { mutableStateOf(initial.onboardingStepCount.toString()) }
    var onboardingFreqMode by remember { mutableStateOf(initial.onboardingFrequencyMode) }

    var continueLinkEnabled by remember { mutableStateOf(initial.continueButtonLinkEnabled) }
    var continueUrl by remember { mutableStateOf(initial.continueButtonUrl) }
    var continueLinkFreq by remember { mutableStateOf(initial.continueLinkFrequency.toString()) }
    var actionUrl by remember { mutableStateOf(initial.actionButtonUrl) }
    var actionLabel by remember { mutableStateOf(initial.actionButtonLabel) }

    var adsEnabled by remember { mutableStateOf(initial.adsEnabled) }
    var bannerEnabled by remember { mutableStateOf(initial.bannerAdEnabled) }
    var bannerUnit by remember { mutableStateOf(initial.bannerAdUnitId) }
    var mrecEnabled by remember { mutableStateOf(initial.mrecAdEnabled) }
    var mrecUnit by remember { mutableStateOf(initial.mrecAdUnitId) }
    var nativeEnabled by remember { mutableStateOf(initial.nativeAdEnabled) }
    var nativeUnit by remember { mutableStateOf(initial.nativeAdUnitId) }
    var nativeFreq by remember { mutableStateOf(initial.nativeAdFrequency.toString()) }
    var interstitialEnabled by remember { mutableStateOf(initial.interstitialAdEnabled) }
    var interstitialUnit by remember { mutableStateOf(initial.interstitialAdUnitId) }
    var interstitialInterval by remember { mutableStateOf(initial.interstitialStepInterval.toString()) }
    var interstitialCooldown by remember { mutableStateOf(initial.interstitialCooldownSeconds.toString()) }
    var appOpenEnabled by remember { mutableStateOf(initial.appOpenAdEnabled) }
    var appOpenUnit by remember { mutableStateOf(initial.appOpenAdUnitId) }
    var appOpenCooldown by remember { mutableStateOf(initial.appOpenCooldownSeconds.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Test Remote Config Locally",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ConfigSectionHeading("FCM Push Prompt")
                ConfigSwitchRow(
                    label = "FCM Notification Prompt",
                    checked = fcmEnabled,
                    tag = "toggle_fcm_prompt_remote",
                    onCheckedChange = { fcmEnabled = it }
                )
                OutlinedTextField(
                    value = fcmTitle,
                    onValueChange = { fcmTitle = it },
                    label = { Text("FCM Prompt Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fcmMessage,
                    onValueChange = { fcmMessage = it },
                    label = { Text("FCM Prompt Message") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fcmTopic,
                    onValueChange = { fcmTopic = it },
                    label = { Text("FCM Topic") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ConfigSectionHeading("Home Launcher & Setup Frequency")
                ConfigSwitchRow(
                    label = "Home Launcher Prompt",
                    checked = launcherEnabled,
                    tag = "toggle_home_launcher_remote",
                    onCheckedChange = { launcherEnabled = it }
                )
                OutlinedTextField(
                    value = launcherFrequency,
                    onValueChange = { launcherFrequency = it.filter(Char::isDigit) },
                    label = { Text("Launcher Prompt Frequency (0=once, 1=every launch)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ConfigSwitchRow(
                    label = "Onboarding Setup Flow",
                    checked = onboardingEnabled,
                    tag = "toggle_onboarding_remote",
                    onCheckedChange = { onboardingEnabled = it }
                )
                OutlinedTextField(
                    value = onboardingStepCount,
                    onValueChange = { onboardingStepCount = it.filter(Char::isDigit) },
                    label = { Text("Setup Screens Count (1-12)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("once", "daily", "every_launch").forEach { mode ->
                        FilterChip(
                            selected = onboardingFreqMode == mode,
                            onClick = { onboardingFreqMode = mode },
                            label = { Text(mode, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ConfigSectionHeading("Continue Button & Chrome Links")
                ConfigSwitchRow(
                    label = "Continue Button Chrome Link",
                    checked = continueLinkEnabled,
                    tag = "toggle_continue_link_remote",
                    onCheckedChange = { continueLinkEnabled = it }
                )
                OutlinedTextField(
                    value = continueUrl,
                    onValueChange = { continueUrl = it },
                    label = { Text("Continue Button URL") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_continue_url")
                )
                OutlinedTextField(
                    value = continueLinkFreq,
                    onValueChange = { continueLinkFreq = it.filter(Char::isDigit) },
                    label = { Text("Continue URL Frequency (every N clicks)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = actionUrl,
                    onValueChange = { actionUrl = it },
                    label = { Text("Main Chrome Button URL") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_action_url")
                )
                OutlinedTextField(
                    value = actionLabel,
                    onValueChange = { actionLabel = it },
                    label = { Text("Main Chrome Button Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ConfigSectionHeading("Google Mobile Ads Units & Frequencies")
                ConfigSwitchRow(
                    label = "Master Ads Switch",
                    checked = adsEnabled,
                    tag = "toggle_ads_remote",
                    onCheckedChange = { adsEnabled = it }
                )

                ConfigSwitchRow(
                    label = "Banner Ad",
                    checked = bannerEnabled,
                    tag = "toggle_banner_ad_remote",
                    onCheckedChange = { bannerEnabled = it }
                )
                OutlinedTextField(
                    value = bannerUnit,
                    onValueChange = { bannerUnit = it },
                    label = { Text("Banner Ad Unit ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_banner_unit")
                )

                ConfigSwitchRow(
                    label = "Medium Rectangle Ad (300×250)",
                    checked = mrecEnabled,
                    tag = "toggle_mrec_ad_remote",
                    onCheckedChange = { mrecEnabled = it }
                )
                OutlinedTextField(
                    value = mrecUnit,
                    onValueChange = { mrecUnit = it },
                    label = { Text("MREC Ad Unit ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_mrec_unit")
                )

                ConfigSwitchRow(
                    label = "Native Ad (Medium Rectangle)",
                    checked = nativeEnabled,
                    tag = "toggle_native_ad_remote",
                    onCheckedChange = { nativeEnabled = it }
                )
                OutlinedTextField(
                    value = nativeUnit,
                    onValueChange = { nativeUnit = it },
                    label = { Text("Native Ad Unit ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_native_unit")
                )
                OutlinedTextField(
                    value = nativeFreq,
                    onValueChange = { nativeFreq = it.filter(Char::isDigit) },
                    label = { Text("Native Ad Frequency (every N screens)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ConfigSwitchRow(
                    label = "Interstitial Ad",
                    checked = interstitialEnabled,
                    tag = "toggle_interstitial_ad_remote",
                    onCheckedChange = { interstitialEnabled = it }
                )
                OutlinedTextField(
                    value = interstitialUnit,
                    onValueChange = { interstitialUnit = it },
                    label = { Text("Interstitial Ad Unit ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_interstitial_unit")
                )
                OutlinedTextField(
                    value = interstitialInterval,
                    onValueChange = { interstitialInterval = it.filter(Char::isDigit) },
                    label = { Text("Interstitial Step Interval (1-12)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = interstitialCooldown,
                    onValueChange = { interstitialCooldown = it.filter(Char::isDigit) },
                    label = { Text("Interstitial Cooldown (seconds)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ConfigSwitchRow(
                    label = "App Open Ad",
                    checked = appOpenEnabled,
                    tag = "toggle_app_open_ad_remote",
                    onCheckedChange = { appOpenEnabled = it }
                )
                OutlinedTextField(
                    value = appOpenUnit,
                    onValueChange = { appOpenUnit = it },
                    label = { Text("App Open Ad Unit ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_remote_app_open_unit")
                )
                OutlinedTextField(
                    value = appOpenCooldown,
                    onValueChange = { appOpenCooldown = it.filter(Char::isDigit) },
                    label = { Text("App Open Cooldown (seconds)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            fcmPromptEnabled = fcmEnabled,
                            fcmPromptTitle = fcmTitle.trim().ifBlank { RemoteAppConfig.DEFAULT_FCM_PROMPT_TITLE },
                            fcmPromptMessage = fcmMessage.trim().ifBlank { RemoteAppConfig.DEFAULT_FCM_PROMPT_MESSAGE },
                            fcmTopic = fcmTopic.trim().ifBlank { RemoteAppConfig.DEFAULT_FCM_TOPIC },
                            homeLauncherPromptEnabled = launcherEnabled,
                            homeLauncherPromptFrequency = (launcherFrequency.toIntOrNull() ?: 1).coerceIn(0, 30),
                            onboardingEnabled = onboardingEnabled,
                            onboardingStepCount = (onboardingStepCount.toIntOrNull() ?: 12).coerceIn(1, 12),
                            onboardingFrequencyMode = onboardingFreqMode,
                            continueButtonLinkEnabled = continueLinkEnabled,
                            continueButtonUrl = normalizeWebUrl(continueUrl),
                            continueLinkFrequency = (continueLinkFreq.toIntOrNull() ?: 1).coerceIn(1, 12),
                            actionButtonUrl = normalizeWebUrl(actionUrl),
                            actionButtonLabel = actionLabel.trim().ifBlank { RemoteAppConfig.DEFAULT_ACTION_BUTTON_LABEL },
                            adsEnabled = adsEnabled,
                            bannerAdEnabled = bannerEnabled,
                            bannerAdUnitId = bannerUnit.trim(),
                            mrecAdEnabled = mrecEnabled,
                            mrecAdUnitId = mrecUnit.trim(),
                            nativeAdEnabled = nativeEnabled,
                            nativeAdUnitId = nativeUnit.trim(),
                            nativeAdFrequency = (nativeFreq.toIntOrNull() ?: 1).coerceIn(1, 12),
                            interstitialAdEnabled = interstitialEnabled,
                            interstitialAdUnitId = interstitialUnit.trim(),
                            interstitialStepInterval = (interstitialInterval.toIntOrNull() ?: 3).coerceIn(1, 12),
                            interstitialCooldownSeconds = (interstitialCooldown.toIntOrNull() ?: 30).coerceIn(0, 600),
                            appOpenAdEnabled = appOpenEnabled,
                            appOpenAdUnitId = appOpenUnit.trim(),
                            appOpenCooldownSeconds = (appOpenCooldown.toIntOrNull() ?: 60).coerceIn(0, 600)
                        )
                    )
                },
                enabled = actionUrl.isNotBlank() && continueUrl.isNotBlank(),
                modifier = Modifier.testTag("save_remote_config_button")
            ) {
                Text("Apply Preview")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun normalizeWebUrl(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
        trimmed
    } else {
        "https://$trimmed"
    }
}
