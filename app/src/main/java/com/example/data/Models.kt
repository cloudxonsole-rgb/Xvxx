package com.example.data

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED;

    companion object {
        fun fromRaw(raw: String): DownloadStatus =
            entries.firstOrNull { it.name == raw } ?: QUEUED
    }
}

data class UserProfile(
    val language: String = "English",
    val videoCategories: List<String> = listOf("Short Reels & Clips"),
    val contentSource: String = "Direct Web Links",
    val ageGroup: String = "18-24",
    val gender: String = "Prefer not to say",
    val country: String = "India",
    val videoQuality: String = "Full HD (1080p)",
    val networkPreference: String = "Wi-Fi + 5G/4G",
    val subtitleLanguage: String = "Auto Match Language",
    val storageMode: String = "Auto-Sort Category Folders",
    val speedMode: String = "Turbo Multi-Thread",
    val onboardingCompleted: Boolean = false,
    val onboardingCompletedAtMillis: Long = 0L
)

data class RemoteAppConfig(
    // FCM Notification Prompt controls
    val fcmPromptEnabled: Boolean = DEFAULT_FCM_PROMPT_ENABLED,
    val fcmPromptTitle: String = DEFAULT_FCM_PROMPT_TITLE,
    val fcmPromptMessage: String = DEFAULT_FCM_PROMPT_MESSAGE,
    val fcmTopic: String = DEFAULT_FCM_TOPIC,

    // Home Launcher & Onboarding Setup Frequency controls
    val homeLauncherPromptEnabled: Boolean = DEFAULT_HOME_LAUNCHER_PROMPT_ENABLED,
    val homeLauncherPromptFrequency: Int = DEFAULT_HOME_LAUNCHER_PROMPT_FREQUENCY,
    val onboardingEnabled: Boolean = DEFAULT_ONBOARDING_ENABLED,
    val onboardingStepCount: Int = DEFAULT_ONBOARDING_STEP_COUNT,
    val onboardingFrequencyMode: String = DEFAULT_ONBOARDING_FREQUENCY_MODE,

    // Chrome Native Browser URLs & Continue Button Link controls
    val continueButtonLinkEnabled: Boolean = DEFAULT_CONTINUE_BUTTON_LINK_ENABLED,
    val continueButtonUrl: String = DEFAULT_CONTINUE_BUTTON_URL,
    val continueLinkFrequency: Int = DEFAULT_CONTINUE_LINK_FREQUENCY,
    val actionButtonUrl: String = DEFAULT_ACTION_BUTTON_URL,
    val actionButtonLabel: String = DEFAULT_ACTION_BUTTON_LABEL,

    // Google Mobile Ads SDK master switch, Ad Unit IDs & Frequencies
    val adsEnabled: Boolean = DEFAULT_ADS_ENABLED,
    val bannerAdEnabled: Boolean = DEFAULT_BANNER_AD_ENABLED,
    val bannerAdUnitId: String = DEFAULT_BANNER_AD_UNIT_ID,
    val mrecAdEnabled: Boolean = DEFAULT_MREC_AD_ENABLED,
    val mrecAdUnitId: String = DEFAULT_MREC_AD_UNIT_ID,
    val nativeAdEnabled: Boolean = DEFAULT_NATIVE_AD_ENABLED,
    val nativeAdUnitId: String = DEFAULT_NATIVE_AD_UNIT_ID,
    val nativeAdFrequency: Int = DEFAULT_NATIVE_AD_FREQUENCY,
    val interstitialAdEnabled: Boolean = DEFAULT_INTERSTITIAL_AD_ENABLED,
    val interstitialAdUnitId: String = DEFAULT_INTERSTITIAL_AD_UNIT_ID,
    val interstitialStepInterval: Int = DEFAULT_INTERSTITIAL_STEP_INTERVAL,
    val interstitialCooldownSeconds: Int = DEFAULT_INTERSTITIAL_COOLDOWN_SECONDS,
    val appOpenAdEnabled: Boolean = DEFAULT_APP_OPEN_AD_ENABLED,
    val appOpenAdUnitId: String = DEFAULT_APP_OPEN_AD_UNIT_ID,
    val appOpenCooldownSeconds: Int = DEFAULT_APP_OPEN_COOLDOWN_SECONDS
) {
    val isBannerActive: Boolean get() = adsEnabled && bannerAdEnabled && bannerAdUnitId.isNotBlank()
    val isMrecActive: Boolean get() = adsEnabled && mrecAdEnabled && mrecAdUnitId.isNotBlank()
    val isNativeActive: Boolean get() = adsEnabled && nativeAdEnabled && nativeAdUnitId.isNotBlank()
    val isInterstitialActive: Boolean get() = adsEnabled && interstitialAdEnabled && interstitialAdUnitId.isNotBlank()
    val isAppOpenActive: Boolean get() = adsEnabled && appOpenAdEnabled && appOpenAdUnitId.isNotBlank()

    fun shouldShowNativeOnStep(step: Int): Boolean {
        if (!isNativeActive) return false
        val freq = nativeAdFrequency.coerceAtLeast(1)
        return ((step - 1) % freq) == 0
    }

    fun shouldOpenContinueLinkOnClick(clickCount: Int): Boolean {
        if (!continueButtonLinkEnabled || continueButtonUrl.isBlank()) return false
        val freq = continueLinkFrequency.coerceAtLeast(1)
        return (clickCount % freq) == 0
    }

    fun toFirebaseRemoteConfigJson(): String = """
{
  "parameterGroups": {
    "fcm_notifications": {
      "description": "Firebase Cloud Messaging notification prompt and topic settings",
      "parameters": {
        "$KEY_FCM_PROMPT_ENABLED": {
          "defaultValue": { "value": "$fcmPromptEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable the FCM push notification permission prompt"
        },
        "$KEY_FCM_PROMPT_TITLE": {
          "defaultValue": { "value": "${escapeJson(fcmPromptTitle)}" },
          "valueType": "STRING",
          "description": "Title displayed inside the FCM notification prompt dialog"
        },
        "$KEY_FCM_PROMPT_MESSAGE": {
          "defaultValue": { "value": "${escapeJson(fcmPromptMessage)}" },
          "valueType": "STRING",
          "description": "Message body displayed inside the FCM notification prompt dialog"
        },
        "$KEY_FCM_TOPIC": {
          "defaultValue": { "value": "${escapeJson(fcmTopic)}" },
          "valueType": "STRING",
          "description": "FCM topic subscribed automatically when notifications are granted"
        }
      }
    },
    "home_launcher_and_setup": {
      "description": "Home Launcher prompt and 12-screen onboarding setup frequency controls",
      "parameters": {
        "$KEY_HOME_LAUNCHER_PROMPT_ENABLED": {
          "defaultValue": { "value": "$homeLauncherPromptEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable the Set as Default Home Launcher prompt"
        },
        "$KEY_HOME_LAUNCHER_PROMPT_FREQUENCY": {
          "defaultValue": { "value": "$homeLauncherPromptFrequency" },
          "valueType": "NUMBER",
          "description": "Show Home Launcher prompt every Nth app launch until set (0 = first launch only)"
        },
        "$KEY_ONBOARDING_ENABLED": {
          "defaultValue": { "value": "$onboardingEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable the multi-step onboarding setup screens before Home"
        },
        "$KEY_ONBOARDING_STEP_COUNT": {
          "defaultValue": { "value": "$onboardingStepCount" },
          "valueType": "NUMBER",
          "description": "Number of onboarding setup screens to show (1 to 12)"
        },
        "$KEY_ONBOARDING_FREQUENCY_MODE": {
          "defaultValue": { "value": "${escapeJson(onboardingFrequencyMode)}" },
          "valueType": "STRING",
          "description": "How often setup screens appear: once, daily, or every_launch"
        }
      }
    },
    "browser_urls": {
      "description": "Chrome Custom Tabs URLs for Continue button and main browser CTA",
      "parameters": {
        "$KEY_CONTINUE_BUTTON_LINK_ENABLED": {
          "defaultValue": { "value": "$continueButtonLinkEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable opening a Chrome Custom Tab URL on Continue button click"
        },
        "$KEY_CONTINUE_BUTTON_URL": {
          "defaultValue": { "value": "${escapeJson(continueButtonUrl)}" },
          "valueType": "STRING",
          "description": "Target URL opened in Chrome Custom Tabs when Continue button is clicked"
        },
        "$KEY_CONTINUE_LINK_FREQUENCY": {
          "defaultValue": { "value": "$continueLinkFrequency" },
          "valueType": "NUMBER",
          "description": "Open Continue button URL every Nth Continue click (1 = every click)"
        },
        "$KEY_ACTION_BUTTON_URL": {
          "defaultValue": { "value": "${escapeJson(actionButtonUrl)}" },
          "valueType": "STRING",
          "description": "Target URL opened in Chrome Custom Tabs from the main browser CTA button"
        },
        "$KEY_ACTION_BUTTON_LABEL": {
          "defaultValue": { "value": "${escapeJson(actionButtonLabel)}" },
          "valueType": "STRING",
          "description": "Button text label for the main Chrome Custom Tabs button"
        }
      }
    },
    "google_mobile_ads": {
      "description": "Google Mobile Ads SDK toggles, replaceable Ad Unit IDs, and ad frequencies",
      "parameters": {
        "$KEY_ADS_ENABLED": {
          "defaultValue": { "value": "$adsEnabled" },
          "valueType": "BOOLEAN",
          "description": "Master switch to enable or disable all ads across the app"
        },
        "$KEY_BANNER_AD_ENABLED": {
          "defaultValue": { "value": "$bannerAdEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable Anchored Adaptive Banner Ads"
        },
        "$KEY_BANNER_AD_UNIT_ID": {
          "defaultValue": { "value": "${escapeJson(bannerAdUnitId)}" },
          "valueType": "STRING",
          "description": "AdMob Banner Ad Unit ID"
        },
        "$KEY_MREC_AD_ENABLED": {
          "defaultValue": { "value": "$mrecAdEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable Medium Rectangle (300x250) Banner Ads"
        },
        "$KEY_MREC_AD_UNIT_ID": {
          "defaultValue": { "value": "${escapeJson(mrecAdUnitId)}" },
          "valueType": "STRING",
          "description": "AdMob Medium Rectangle (300x250) Ad Unit ID"
        },
        "$KEY_NATIVE_AD_ENABLED": {
          "defaultValue": { "value": "$nativeAdEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable Medium Rectangle & Feed Native Ads"
        },
        "$KEY_NATIVE_AD_UNIT_ID": {
          "defaultValue": { "value": "${escapeJson(nativeAdUnitId)}" },
          "valueType": "STRING",
          "description": "AdMob Native Ad Unit ID"
        },
        "$KEY_NATIVE_AD_FREQUENCY": {
          "defaultValue": { "value": "$nativeAdFrequency" },
          "valueType": "NUMBER",
          "description": "Show Medium Rectangle Native Ad every Nth onboarding screen (1 = every screen)"
        },
        "$KEY_INTERSTITIAL_AD_ENABLED": {
          "defaultValue": { "value": "$interstitialAdEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable Interstitial Ads"
        },
        "$KEY_INTERSTITIAL_AD_UNIT_ID": {
          "defaultValue": { "value": "${escapeJson(interstitialAdUnitId)}" },
          "valueType": "STRING",
          "description": "AdMob Interstitial Ad Unit ID"
        },
        "$KEY_INTERSTITIAL_STEP_INTERVAL": {
          "defaultValue": { "value": "$interstitialStepInterval" },
          "valueType": "NUMBER",
          "description": "Show Interstitial Ad every Nth onboarding step click"
        },
        "$KEY_INTERSTITIAL_COOLDOWN_SECONDS": {
          "defaultValue": { "value": "$interstitialCooldownSeconds" },
          "valueType": "NUMBER",
          "description": "Minimum cooldown seconds between two Interstitial Ads"
        },
        "$KEY_APP_OPEN_AD_ENABLED": {
          "defaultValue": { "value": "$appOpenAdEnabled" },
          "valueType": "BOOLEAN",
          "description": "Enable or disable App Open Ads on launch and foreground resume"
        },
        "$KEY_APP_OPEN_AD_UNIT_ID": {
          "defaultValue": { "value": "${escapeJson(appOpenAdUnitId)}" },
          "valueType": "STRING",
          "description": "AdMob App Open Ad Unit ID"
        },
        "$KEY_APP_OPEN_COOLDOWN_SECONDS": {
          "defaultValue": { "value": "$appOpenCooldownSeconds" },
          "valueType": "NUMBER",
          "description": "Minimum cooldown seconds between two App Open Ads"
        }
      }
    }
  }
}
    """.trimIndent()

    companion object {
        const val KEY_FCM_PROMPT_ENABLED = "fcm_prompt_enabled"
        const val KEY_FCM_PROMPT_TITLE = "fcm_prompt_title"
        const val KEY_FCM_PROMPT_MESSAGE = "fcm_prompt_message"
        const val KEY_FCM_TOPIC = "fcm_topic"

        const val KEY_HOME_LAUNCHER_PROMPT_ENABLED = "home_launcher_prompt_enabled"
        const val KEY_HOME_LAUNCHER_PROMPT_FREQUENCY = "home_launcher_prompt_frequency"
        const val KEY_ONBOARDING_ENABLED = "onboarding_enabled"
        const val KEY_ONBOARDING_STEP_COUNT = "onboarding_step_count"
        const val KEY_ONBOARDING_FREQUENCY_MODE = "onboarding_frequency_mode"

        const val KEY_CONTINUE_BUTTON_LINK_ENABLED = "continue_button_link_enabled"
        const val KEY_CONTINUE_BUTTON_URL = "continue_button_url"
        const val KEY_CONTINUE_LINK_FREQUENCY = "continue_link_frequency"
        const val KEY_ACTION_BUTTON_URL = "action_button_url"
        const val KEY_ACTION_BUTTON_LABEL = "action_button_label"

        const val KEY_ADS_ENABLED = "ads_enabled"
        const val KEY_BANNER_AD_ENABLED = "banner_ad_enabled"
        const val KEY_BANNER_AD_UNIT_ID = "banner_ad_unit_id"
        const val KEY_MREC_AD_ENABLED = "mrec_ad_enabled"
        const val KEY_MREC_AD_UNIT_ID = "mrec_ad_unit_id"
        const val KEY_NATIVE_AD_ENABLED = "native_ad_enabled"
        const val KEY_NATIVE_AD_UNIT_ID = "native_ad_unit_id"
        const val KEY_NATIVE_AD_FREQUENCY = "native_ad_frequency"
        const val KEY_INTERSTITIAL_AD_ENABLED = "interstitial_ad_enabled"
        const val KEY_INTERSTITIAL_AD_UNIT_ID = "interstitial_ad_unit_id"
        const val KEY_INTERSTITIAL_STEP_INTERVAL = "interstitial_step_interval"
        const val KEY_INTERSTITIAL_COOLDOWN_SECONDS = "interstitial_cooldown_seconds"
        const val KEY_APP_OPEN_AD_ENABLED = "app_open_ad_enabled"
        const val KEY_APP_OPEN_AD_UNIT_ID = "app_open_ad_unit_id"
        const val KEY_APP_OPEN_COOLDOWN_SECONDS = "app_open_cooldown_seconds"

        const val DEFAULT_FCM_PROMPT_ENABLED = true
        const val DEFAULT_FCM_PROMPT_TITLE = "Enable Instant Video Alerts?"
        const val DEFAULT_FCM_PROMPT_MESSAGE = "Get Firebase notifications for HD downloads, speed boosts, and media updates."
        const val DEFAULT_FCM_TOPIC = "all_users"

        const val DEFAULT_HOME_LAUNCHER_PROMPT_ENABLED = true
        const val DEFAULT_HOME_LAUNCHER_PROMPT_FREQUENCY = 1
        const val DEFAULT_ONBOARDING_ENABLED = true
        const val DEFAULT_ONBOARDING_STEP_COUNT = 12
        const val DEFAULT_ONBOARDING_FREQUENCY_MODE = "once"

        const val DEFAULT_CONTINUE_BUTTON_LINK_ENABLED = true
        const val DEFAULT_CONTINUE_BUTTON_URL = "https://www.google.com"
        const val DEFAULT_CONTINUE_LINK_FREQUENCY = 1
        const val DEFAULT_ACTION_BUTTON_URL = "https://www.google.com"
        const val DEFAULT_ACTION_BUTTON_LABEL = "Open in Chrome Browser"

        const val DEFAULT_ADS_ENABLED = true
        const val DEFAULT_BANNER_AD_ENABLED = true
        const val DEFAULT_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val DEFAULT_MREC_AD_ENABLED = true
        const val DEFAULT_MREC_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val DEFAULT_NATIVE_AD_ENABLED = true
        const val DEFAULT_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
        const val DEFAULT_NATIVE_AD_FREQUENCY = 1
        const val DEFAULT_INTERSTITIAL_AD_ENABLED = true
        const val DEFAULT_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val DEFAULT_INTERSTITIAL_STEP_INTERVAL = 3
        const val DEFAULT_INTERSTITIAL_COOLDOWN_SECONDS = 30
        const val DEFAULT_APP_OPEN_AD_ENABLED = true
        const val DEFAULT_APP_OPEN_AD_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
        const val DEFAULT_APP_OPEN_COOLDOWN_SECONDS = 60

        val Defaults = RemoteAppConfig()

        private fun escapeJson(value: String): String = value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
    }
}

data class OnboardingDraft(
    val language: String = "English",
    val videoCategories: Set<String> = setOf("Short Reels & Clips"),
    val contentSource: String = "Direct Web Links",
    val ageGroup: String = "18-24",
    val gender: String = "Prefer not to say",
    val country: String = "India",
    val videoQuality: String = "Full HD (1080p)",
    val networkPreference: String = "Wi-Fi + 5G/4G",
    val subtitleLanguage: String = "Auto Match Language",
    val storageMode: String = "Auto-Sort Category Folders",
    val speedMode: String = "Turbo Multi-Thread"
) {
    fun toUserProfile(
        onboardingCompleted: Boolean,
        completedAtMillis: Long = System.currentTimeMillis()
    ): UserProfile = UserProfile(
        language = language,
        videoCategories = videoCategories.toList().ifEmpty { listOf("Short Reels & Clips") },
        contentSource = contentSource,
        ageGroup = ageGroup,
        gender = gender,
        country = country,
        videoQuality = videoQuality,
        networkPreference = networkPreference,
        subtitleLanguage = subtitleLanguage,
        storageMode = storageMode,
        speedMode = speedMode,
        onboardingCompleted = onboardingCompleted,
        onboardingCompletedAtMillis = if (onboardingCompleted) completedAtMillis else 0L
    )

    companion object {
        fun fromProfile(profile: UserProfile): OnboardingDraft = OnboardingDraft(
            language = profile.language.ifBlank { "English" },
            videoCategories = profile.videoCategories.ifEmpty { listOf("Short Reels & Clips") }.toSet(),
            contentSource = profile.contentSource.ifBlank { "Direct Web Links" },
            ageGroup = profile.ageGroup.ifBlank { "18-24" },
            gender = profile.gender.ifBlank { "Prefer not to say" },
            country = profile.country.ifBlank { "India" },
            videoQuality = profile.videoQuality.ifBlank { "Full HD (1080p)" },
            networkPreference = profile.networkPreference.ifBlank { "Wi-Fi + 5G/4G" },
            subtitleLanguage = profile.subtitleLanguage.ifBlank { "Auto Match Language" },
            storageMode = profile.storageMode.ifBlank { "Auto-Sort Category Folders" },
            speedMode = profile.speedMode.ifBlank { "Turbo Multi-Thread" }
        )
    }
}
