package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class RemoteConfigManager {
    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig

    private val _config = MutableStateFlow(RemoteAppConfig.Defaults)
    val config: StateFlow<RemoteAppConfig> = _config.asStateFlow()

    private val _lastSyncStatus = MutableStateFlow("Initialized defaults")
    val lastSyncStatus: StateFlow<String> = _lastSyncStatus.asStateFlow()

    private val settings = remoteConfigSettings {
        minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0L else 300L
        fetchTimeoutInSeconds = 15L
    }

    init {
        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
            .addOnCompleteListener {
                _config.value = readCurrentValues()
            }
        registerRealtimeListener()
    }

    private fun registerRealtimeListener() {
        try {
            remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
                override fun onUpdate(configUpdate: ConfigUpdate) {
                    remoteConfig.activate().addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            _config.value = readCurrentValues()
                            _lastSyncStatus.value = "Live updated (${configUpdate.updatedKeys.size} keys)"
                            Log.d(TAG, "Real-time Remote Config activated: ${configUpdate.updatedKeys}")
                        }
                    }
                }

                override fun onError(error: FirebaseRemoteConfigException) {
                    Log.w(TAG, "Real-time Remote Config listener error: ${error.message}")
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Unable to attach real-time Remote Config listener: ${e.message}")
        }
    }

    suspend fun fetchAndActivate(): Result<RemoteAppConfig> {
        return try {
            remoteConfig.setConfigSettingsAsync(settings).await()
            remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults).await()
            val activated = remoteConfig.fetchAndActivate().await()
            val updated = readCurrentValues()
            _config.value = updated
            _lastSyncStatus.value = if (activated) {
                "Synced fresh values from Firebase"
            } else {
                "Up-to-date with Firebase Remote Config"
            }
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Remote Config fetch failed, using cached/default values: ${e.message}")
            val fallback = readCurrentValues()
            _config.value = fallback
            _lastSyncStatus.value = "Using cached/default config (${e.localizedMessage ?: "offline"})"
            Result.failure(e)
        }
    }

    private fun readBooleanSafe(key: String, defaultValue: Boolean): Boolean {
        val value = remoteConfig.getValue(key)
        return if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
            defaultValue
        } else {
            value.asBoolean()
        }
    }

    private fun readIntSafe(key: String, defaultValue: Int, min: Int, max: Int): Int {
        val value = remoteConfig.getValue(key)
        if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
            return defaultValue.coerceIn(min, max)
        }
        val parsed = runCatching { value.asLong().toInt() }.getOrElse {
            value.asString().trim().toIntOrNull() ?: defaultValue
        }
        return parsed.coerceIn(min, max)
    }

    private fun readUrl(key: String, defaultValue: String): String {
        val value = remoteConfig.getValue(key)
        if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) return defaultValue
        val raw = value.asString().trim()
        return if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) {
            raw
        } else {
            defaultValue
        }
    }

    private fun readNonBlank(key: String, defaultValue: String): String {
        val value = remoteConfig.getValue(key)
        if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) return defaultValue
        return value.asString().trim().ifBlank { defaultValue }
    }

    private fun readCurrentValues(): RemoteAppConfig {
        val rawFrequencyMode = readNonBlank(
            RemoteAppConfig.KEY_ONBOARDING_FREQUENCY_MODE,
            RemoteAppConfig.DEFAULT_ONBOARDING_FREQUENCY_MODE
        ).lowercase()
        val frequencyMode = if (rawFrequencyMode in setOf("once", "daily", "every_launch")) {
            rawFrequencyMode
        } else {
            RemoteAppConfig.DEFAULT_ONBOARDING_FREQUENCY_MODE
        }

        return RemoteAppConfig(
            fcmPromptEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_FCM_PROMPT_ENABLED,
                RemoteAppConfig.DEFAULT_FCM_PROMPT_ENABLED
            ),
            fcmPromptTitle = readNonBlank(
                RemoteAppConfig.KEY_FCM_PROMPT_TITLE,
                RemoteAppConfig.DEFAULT_FCM_PROMPT_TITLE
            ),
            fcmPromptMessage = readNonBlank(
                RemoteAppConfig.KEY_FCM_PROMPT_MESSAGE,
                RemoteAppConfig.DEFAULT_FCM_PROMPT_MESSAGE
            ),
            fcmTopic = readNonBlank(
                RemoteAppConfig.KEY_FCM_TOPIC,
                RemoteAppConfig.DEFAULT_FCM_TOPIC
            ),
            homeLauncherPromptEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_HOME_LAUNCHER_PROMPT_ENABLED,
                RemoteAppConfig.DEFAULT_HOME_LAUNCHER_PROMPT_ENABLED
            ),
            homeLauncherPromptFrequency = readIntSafe(
                RemoteAppConfig.KEY_HOME_LAUNCHER_PROMPT_FREQUENCY,
                RemoteAppConfig.DEFAULT_HOME_LAUNCHER_PROMPT_FREQUENCY,
                min = 0,
                max = 30
            ),
            onboardingEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_ONBOARDING_ENABLED,
                RemoteAppConfig.DEFAULT_ONBOARDING_ENABLED
            ),
            onboardingStepCount = readIntSafe(
                RemoteAppConfig.KEY_ONBOARDING_STEP_COUNT,
                RemoteAppConfig.DEFAULT_ONBOARDING_STEP_COUNT,
                min = 1,
                max = 12
            ),
            onboardingFrequencyMode = frequencyMode,
            continueButtonLinkEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_CONTINUE_BUTTON_LINK_ENABLED,
                RemoteAppConfig.DEFAULT_CONTINUE_BUTTON_LINK_ENABLED
            ),
            continueButtonUrl = readUrl(
                RemoteAppConfig.KEY_CONTINUE_BUTTON_URL,
                RemoteAppConfig.DEFAULT_CONTINUE_BUTTON_URL
            ),
            continueLinkFrequency = readIntSafe(
                RemoteAppConfig.KEY_CONTINUE_LINK_FREQUENCY,
                RemoteAppConfig.DEFAULT_CONTINUE_LINK_FREQUENCY,
                min = 1,
                max = 12
            ),
            actionButtonUrl = readUrl(
                RemoteAppConfig.KEY_ACTION_BUTTON_URL,
                RemoteAppConfig.DEFAULT_ACTION_BUTTON_URL
            ),
            actionButtonLabel = readNonBlank(
                RemoteAppConfig.KEY_ACTION_BUTTON_LABEL,
                RemoteAppConfig.DEFAULT_ACTION_BUTTON_LABEL
            ),
            adsEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_ADS_ENABLED,
                RemoteAppConfig.DEFAULT_ADS_ENABLED
            ),
            bannerAdEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_BANNER_AD_ENABLED,
                RemoteAppConfig.DEFAULT_BANNER_AD_ENABLED
            ),
            bannerAdUnitId = readNonBlank(
                RemoteAppConfig.KEY_BANNER_AD_UNIT_ID,
                RemoteAppConfig.DEFAULT_BANNER_AD_UNIT_ID
            ),
            mrecAdEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_MREC_AD_ENABLED,
                RemoteAppConfig.DEFAULT_MREC_AD_ENABLED
            ),
            mrecAdUnitId = readNonBlank(
                RemoteAppConfig.KEY_MREC_AD_UNIT_ID,
                RemoteAppConfig.DEFAULT_MREC_AD_UNIT_ID
            ),
            nativeAdEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_NATIVE_AD_ENABLED,
                RemoteAppConfig.DEFAULT_NATIVE_AD_ENABLED
            ),
            nativeAdUnitId = readNonBlank(
                RemoteAppConfig.KEY_NATIVE_AD_UNIT_ID,
                RemoteAppConfig.DEFAULT_NATIVE_AD_UNIT_ID
            ),
            nativeAdFrequency = readIntSafe(
                RemoteAppConfig.KEY_NATIVE_AD_FREQUENCY,
                RemoteAppConfig.DEFAULT_NATIVE_AD_FREQUENCY,
                min = 1,
                max = 12
            ),
            interstitialAdEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_INTERSTITIAL_AD_ENABLED,
                RemoteAppConfig.DEFAULT_INTERSTITIAL_AD_ENABLED
            ),
            interstitialAdUnitId = readNonBlank(
                RemoteAppConfig.KEY_INTERSTITIAL_AD_UNIT_ID,
                RemoteAppConfig.DEFAULT_INTERSTITIAL_AD_UNIT_ID
            ),
            interstitialStepInterval = readIntSafe(
                RemoteAppConfig.KEY_INTERSTITIAL_STEP_INTERVAL,
                RemoteAppConfig.DEFAULT_INTERSTITIAL_STEP_INTERVAL,
                min = 1,
                max = 12
            ),
            interstitialCooldownSeconds = readIntSafe(
                RemoteAppConfig.KEY_INTERSTITIAL_COOLDOWN_SECONDS,
                RemoteAppConfig.DEFAULT_INTERSTITIAL_COOLDOWN_SECONDS,
                min = 0,
                max = 600
            ),
            appOpenAdEnabled = readBooleanSafe(
                RemoteAppConfig.KEY_APP_OPEN_AD_ENABLED,
                RemoteAppConfig.DEFAULT_APP_OPEN_AD_ENABLED
            ),
            appOpenAdUnitId = readNonBlank(
                RemoteAppConfig.KEY_APP_OPEN_AD_UNIT_ID,
                RemoteAppConfig.DEFAULT_APP_OPEN_AD_UNIT_ID
            ),
            appOpenCooldownSeconds = readIntSafe(
                RemoteAppConfig.KEY_APP_OPEN_COOLDOWN_SECONDS,
                RemoteAppConfig.DEFAULT_APP_OPEN_COOLDOWN_SECONDS,
                min = 0,
                max = 600
            )
        )
    }

    private companion object {
        const val TAG = "RemoteConfigManager"
    }
}
