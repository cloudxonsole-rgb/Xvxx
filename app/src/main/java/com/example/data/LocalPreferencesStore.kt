package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vidPulseDataStore by preferencesDataStore(name = "vidpulse_local_prefs")

class LocalPreferencesStore(private val context: Context) {
    private val keyAppLaunchCount = intPreferencesKey("app_launch_count")
    private val keyLauncherPromptHandled = booleanPreferencesKey("launcher_prompt_handled")
    private val keyLauncherPromptLastLaunch = intPreferencesKey("launcher_prompt_last_launch")
    private val keyFcmPromptHandled = booleanPreferencesKey("fcm_prompt_handled")

    private val keyOnboardingCompleted = booleanPreferencesKey("onboarding_completed")
    private val keyOnboardingCompletedAt = longPreferencesKey("onboarding_completed_at")
    private val keyLanguage = stringPreferencesKey("profile_language")
    private val keyVideoCategories = stringSetPreferencesKey("profile_video_categories")
    private val keyContentSource = stringPreferencesKey("profile_content_source")
    private val keyAgeGroup = stringPreferencesKey("profile_age_group")
    private val keyGender = stringPreferencesKey("profile_gender")
    private val keyCountry = stringPreferencesKey("profile_country")
    private val keyVideoQuality = stringPreferencesKey("profile_video_quality")
    private val keyNetworkPreference = stringPreferencesKey("profile_network")
    private val keySubtitleLanguage = stringPreferencesKey("profile_subtitles")
    private val keyStorageMode = stringPreferencesKey("profile_storage")
    private val keySpeedMode = stringPreferencesKey("profile_speed")

    // Local preview override keys for testing all 29 Remote Config keys live on device
    private val keyUseLocalOverride = booleanPreferencesKey("rc_use_local_override")
    private val keyOverrideFcmEnabled = booleanPreferencesKey("rc_override_fcm_enabled")
    private val keyOverrideFcmTitle = stringPreferencesKey("rc_override_fcm_title")
    private val keyOverrideFcmMessage = stringPreferencesKey("rc_override_fcm_message")
    private val keyOverrideFcmTopic = stringPreferencesKey("rc_override_fcm_topic")

    private val keyOverrideLauncher = booleanPreferencesKey("rc_override_launcher")
    private val keyOverrideLauncherFreq = intPreferencesKey("rc_override_launcher_freq")
    private val keyOverrideOnboardingEnabled = booleanPreferencesKey("rc_override_onboarding_enabled")
    private val keyOverrideOnboardingStepCount = intPreferencesKey("rc_override_onboarding_step_count")
    private val keyOverrideOnboardingFreqMode = stringPreferencesKey("rc_override_onboarding_freq_mode")

    private val keyOverrideContinueLinkEnabled = booleanPreferencesKey("rc_override_continue_link_enabled")
    private val keyOverrideContinueUrl = stringPreferencesKey("rc_override_continue_url")
    private val keyOverrideContinueLinkFreq = intPreferencesKey("rc_override_continue_link_freq")
    private val keyOverrideUrl = stringPreferencesKey("rc_override_url")
    private val keyOverrideLabel = stringPreferencesKey("rc_override_label")

    private val keyOverrideAds = booleanPreferencesKey("rc_override_ads")
    private val keyOverrideBannerEnabled = booleanPreferencesKey("rc_override_banner_enabled")
    private val keyOverrideBannerId = stringPreferencesKey("rc_override_banner_id")
    private val keyOverrideMrecEnabled = booleanPreferencesKey("rc_override_mrec_enabled")
    private val keyOverrideMrecId = stringPreferencesKey("rc_override_mrec_id")
    private val keyOverrideNativeEnabled = booleanPreferencesKey("rc_override_native_enabled")
    private val keyOverrideNativeId = stringPreferencesKey("rc_override_native_id")
    private val keyOverrideNativeFreq = intPreferencesKey("rc_override_native_freq")
    private val keyOverrideInterstitialEnabled = booleanPreferencesKey("rc_override_interstitial_enabled")
    private val keyOverrideInterstitialId = stringPreferencesKey("rc_override_interstitial_id")
    private val keyOverrideInterstitialInterval = intPreferencesKey("rc_override_interstitial_interval")
    private val keyOverrideInterstitialCooldown = intPreferencesKey("rc_override_interstitial_cooldown")
    private val keyOverrideAppOpenEnabled = booleanPreferencesKey("rc_override_app_open_enabled")
    private val keyOverrideAppOpenId = stringPreferencesKey("rc_override_app_open_id")
    private val keyOverrideAppOpenCooldown = intPreferencesKey("rc_override_app_open_cooldown")

    val appLaunchCount: Flow<Int> = context.vidPulseDataStore.data.map { prefs ->
        prefs[keyAppLaunchCount] ?: 0
    }

    val launcherPromptHandled: Flow<Boolean> = context.vidPulseDataStore.data.map { prefs ->
        prefs[keyLauncherPromptHandled] ?: false
    }

    val launcherPromptLastLaunch: Flow<Int> = context.vidPulseDataStore.data.map { prefs ->
        prefs[keyLauncherPromptLastLaunch] ?: 0
    }

    val fcmPromptHandled: Flow<Boolean> = context.vidPulseDataStore.data.map { prefs ->
        prefs[keyFcmPromptHandled] ?: false
    }

    val userProfile: Flow<UserProfile> = context.vidPulseDataStore.data.map { prefs ->
        UserProfile(
            language = prefs[keyLanguage] ?: "English",
            videoCategories = prefs[keyVideoCategories]?.toList()?.ifEmpty { listOf("Short Reels & Clips") }
                ?: listOf("Short Reels & Clips"),
            contentSource = prefs[keyContentSource] ?: "Direct Web Links",
            ageGroup = prefs[keyAgeGroup] ?: "18-24",
            gender = prefs[keyGender] ?: "Prefer not to say",
            country = prefs[keyCountry] ?: "India",
            videoQuality = prefs[keyVideoQuality] ?: "Full HD (1080p)",
            networkPreference = prefs[keyNetworkPreference] ?: "Wi-Fi + 5G/4G",
            subtitleLanguage = prefs[keySubtitleLanguage] ?: "Auto Match Language",
            storageMode = prefs[keyStorageMode] ?: "Auto-Sort Category Folders",
            speedMode = prefs[keySpeedMode] ?: "Turbo Multi-Thread",
            onboardingCompleted = prefs[keyOnboardingCompleted] ?: false,
            onboardingCompletedAtMillis = prefs[keyOnboardingCompletedAt] ?: 0L
        )
    }

    val localConfigOverride: Flow<RemoteAppConfig?> = context.vidPulseDataStore.data.map { prefs ->
        if (prefs[keyUseLocalOverride] == true) {
            RemoteAppConfig(
                fcmPromptEnabled = prefs[keyOverrideFcmEnabled] ?: RemoteAppConfig.DEFAULT_FCM_PROMPT_ENABLED,
                fcmPromptTitle = prefs[keyOverrideFcmTitle] ?: RemoteAppConfig.DEFAULT_FCM_PROMPT_TITLE,
                fcmPromptMessage = prefs[keyOverrideFcmMessage] ?: RemoteAppConfig.DEFAULT_FCM_PROMPT_MESSAGE,
                fcmTopic = prefs[keyOverrideFcmTopic] ?: RemoteAppConfig.DEFAULT_FCM_TOPIC,
                homeLauncherPromptEnabled = prefs[keyOverrideLauncher]
                    ?: RemoteAppConfig.DEFAULT_HOME_LAUNCHER_PROMPT_ENABLED,
                homeLauncherPromptFrequency = (prefs[keyOverrideLauncherFreq]
                    ?: RemoteAppConfig.DEFAULT_HOME_LAUNCHER_PROMPT_FREQUENCY).coerceIn(0, 30),
                onboardingEnabled = prefs[keyOverrideOnboardingEnabled] ?: RemoteAppConfig.DEFAULT_ONBOARDING_ENABLED,
                onboardingStepCount = (prefs[keyOverrideOnboardingStepCount]
                    ?: RemoteAppConfig.DEFAULT_ONBOARDING_STEP_COUNT).coerceIn(1, 12),
                onboardingFrequencyMode = prefs[keyOverrideOnboardingFreqMode]
                    ?: RemoteAppConfig.DEFAULT_ONBOARDING_FREQUENCY_MODE,
                continueButtonLinkEnabled = prefs[keyOverrideContinueLinkEnabled]
                    ?: RemoteAppConfig.DEFAULT_CONTINUE_BUTTON_LINK_ENABLED,
                continueButtonUrl = prefs[keyOverrideContinueUrl] ?: RemoteAppConfig.DEFAULT_CONTINUE_BUTTON_URL,
                continueLinkFrequency = (prefs[keyOverrideContinueLinkFreq]
                    ?: RemoteAppConfig.DEFAULT_CONTINUE_LINK_FREQUENCY).coerceIn(1, 12),
                actionButtonUrl = prefs[keyOverrideUrl] ?: RemoteAppConfig.DEFAULT_ACTION_BUTTON_URL,
                actionButtonLabel = prefs[keyOverrideLabel] ?: RemoteAppConfig.DEFAULT_ACTION_BUTTON_LABEL,
                adsEnabled = prefs[keyOverrideAds] ?: RemoteAppConfig.DEFAULT_ADS_ENABLED,
                bannerAdEnabled = prefs[keyOverrideBannerEnabled] ?: RemoteAppConfig.DEFAULT_BANNER_AD_ENABLED,
                bannerAdUnitId = prefs[keyOverrideBannerId] ?: RemoteAppConfig.DEFAULT_BANNER_AD_UNIT_ID,
                mrecAdEnabled = prefs[keyOverrideMrecEnabled] ?: RemoteAppConfig.DEFAULT_MREC_AD_ENABLED,
                mrecAdUnitId = prefs[keyOverrideMrecId] ?: RemoteAppConfig.DEFAULT_MREC_AD_UNIT_ID,
                nativeAdEnabled = prefs[keyOverrideNativeEnabled] ?: RemoteAppConfig.DEFAULT_NATIVE_AD_ENABLED,
                nativeAdUnitId = prefs[keyOverrideNativeId] ?: RemoteAppConfig.DEFAULT_NATIVE_AD_UNIT_ID,
                nativeAdFrequency = (prefs[keyOverrideNativeFreq]
                    ?: RemoteAppConfig.DEFAULT_NATIVE_AD_FREQUENCY).coerceIn(1, 12),
                interstitialAdEnabled = prefs[keyOverrideInterstitialEnabled]
                    ?: RemoteAppConfig.DEFAULT_INTERSTITIAL_AD_ENABLED,
                interstitialAdUnitId = prefs[keyOverrideInterstitialId]
                    ?: RemoteAppConfig.DEFAULT_INTERSTITIAL_AD_UNIT_ID,
                interstitialStepInterval = (prefs[keyOverrideInterstitialInterval]
                    ?: RemoteAppConfig.DEFAULT_INTERSTITIAL_STEP_INTERVAL).coerceIn(1, 12),
                interstitialCooldownSeconds = (prefs[keyOverrideInterstitialCooldown]
                    ?: RemoteAppConfig.DEFAULT_INTERSTITIAL_COOLDOWN_SECONDS).coerceIn(0, 600),
                appOpenAdEnabled = prefs[keyOverrideAppOpenEnabled] ?: RemoteAppConfig.DEFAULT_APP_OPEN_AD_ENABLED,
                appOpenAdUnitId = prefs[keyOverrideAppOpenId] ?: RemoteAppConfig.DEFAULT_APP_OPEN_AD_UNIT_ID,
                appOpenCooldownSeconds = (prefs[keyOverrideAppOpenCooldown]
                    ?: RemoteAppConfig.DEFAULT_APP_OPEN_COOLDOWN_SECONDS).coerceIn(0, 600)
            )
        } else {
            null
        }
    }

    suspend fun incrementLaunchCount(): Int {
        var next = 1
        context.vidPulseDataStore.edit { prefs ->
            next = (prefs[keyAppLaunchCount] ?: 0) + 1
            prefs[keyAppLaunchCount] = next
        }
        return next
    }

    suspend fun setLauncherPromptHandled(handled: Boolean, launchNumber: Int = 0) {
        context.vidPulseDataStore.edit { prefs ->
            prefs[keyLauncherPromptHandled] = handled
            if (handled && launchNumber > 0) {
                prefs[keyLauncherPromptLastLaunch] = launchNumber
            } else if (!handled) {
                prefs[keyLauncherPromptLastLaunch] = 0
            }
        }
    }

    suspend fun setFcmPromptHandled(handled: Boolean) {
        context.vidPulseDataStore.edit { prefs ->
            prefs[keyFcmPromptHandled] = handled
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.vidPulseDataStore.edit { prefs ->
            prefs[keyLanguage] = profile.language
            prefs[keyVideoCategories] = profile.videoCategories.toSet()
            prefs[keyContentSource] = profile.contentSource
            prefs[keyAgeGroup] = profile.ageGroup
            prefs[keyGender] = profile.gender
            prefs[keyCountry] = profile.country
            prefs[keyVideoQuality] = profile.videoQuality
            prefs[keyNetworkPreference] = profile.networkPreference
            prefs[keySubtitleLanguage] = profile.subtitleLanguage
            prefs[keyStorageMode] = profile.storageMode
            prefs[keySpeedMode] = profile.speedMode
            prefs[keyOnboardingCompleted] = profile.onboardingCompleted
            prefs[keyOnboardingCompletedAt] = profile.onboardingCompletedAtMillis
        }
    }

    suspend fun saveLocalConfigOverride(config: RemoteAppConfig) {
        context.vidPulseDataStore.edit { prefs ->
            prefs[keyUseLocalOverride] = true
            prefs[keyOverrideFcmEnabled] = config.fcmPromptEnabled
            prefs[keyOverrideFcmTitle] = config.fcmPromptTitle
            prefs[keyOverrideFcmMessage] = config.fcmPromptMessage
            prefs[keyOverrideFcmTopic] = config.fcmTopic
            prefs[keyOverrideLauncher] = config.homeLauncherPromptEnabled
            prefs[keyOverrideLauncherFreq] = config.homeLauncherPromptFrequency.coerceIn(0, 30)
            prefs[keyOverrideOnboardingEnabled] = config.onboardingEnabled
            prefs[keyOverrideOnboardingStepCount] = config.onboardingStepCount.coerceIn(1, 12)
            prefs[keyOverrideOnboardingFreqMode] = config.onboardingFrequencyMode
            prefs[keyOverrideContinueLinkEnabled] = config.continueButtonLinkEnabled
            prefs[keyOverrideContinueUrl] = config.continueButtonUrl
            prefs[keyOverrideContinueLinkFreq] = config.continueLinkFrequency.coerceIn(1, 12)
            prefs[keyOverrideUrl] = config.actionButtonUrl
            prefs[keyOverrideLabel] = config.actionButtonLabel
            prefs[keyOverrideAds] = config.adsEnabled
            prefs[keyOverrideBannerEnabled] = config.bannerAdEnabled
            prefs[keyOverrideBannerId] = config.bannerAdUnitId
            prefs[keyOverrideMrecEnabled] = config.mrecAdEnabled
            prefs[keyOverrideMrecId] = config.mrecAdUnitId
            prefs[keyOverrideNativeEnabled] = config.nativeAdEnabled
            prefs[keyOverrideNativeId] = config.nativeAdUnitId
            prefs[keyOverrideNativeFreq] = config.nativeAdFrequency.coerceIn(1, 12)
            prefs[keyOverrideInterstitialEnabled] = config.interstitialAdEnabled
            prefs[keyOverrideInterstitialId] = config.interstitialAdUnitId
            prefs[keyOverrideInterstitialInterval] = config.interstitialStepInterval.coerceIn(1, 12)
            prefs[keyOverrideInterstitialCooldown] = config.interstitialCooldownSeconds.coerceIn(0, 600)
            prefs[keyOverrideAppOpenEnabled] = config.appOpenAdEnabled
            prefs[keyOverrideAppOpenId] = config.appOpenAdUnitId
            prefs[keyOverrideAppOpenCooldown] = config.appOpenCooldownSeconds.coerceIn(0, 600)
        }
    }

    suspend fun clearLocalConfigOverride() {
        context.vidPulseDataStore.edit { prefs ->
            prefs[keyUseLocalOverride] = false
        }
    }
}
