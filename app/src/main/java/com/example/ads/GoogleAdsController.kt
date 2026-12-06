package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.data.RemoteAppConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

data class AdSdkStatus(
    val sdkInitialized: Boolean = false,
    val appOpenReady: Boolean = false,
    val interstitialReady: Boolean = false,
    val lastAppOpenMessage: String = "Idle",
    val lastInterstitialMessage: String = "Idle"
)

class GoogleAdsController(private val appContext: Context) {

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMillis: Long = 0L
    private var lastAppOpenShownMillis: Long = 0L
    private var isLoadingAppOpen: Boolean = false
    private var isShowingAppOpen: Boolean = false
    private var loadedAppOpenUnitId: String? = null

    private var interstitialAd: InterstitialAd? = null
    private var lastInterstitialShownMillis: Long = 0L
    private var isLoadingInterstitial: Boolean = false
    private var isShowingInterstitial: Boolean = false
    private var loadedInterstitialUnitId: String? = null

    @Volatile
    private var latestConfig: RemoteAppConfig = RemoteAppConfig.Defaults

    private val _status = MutableStateFlow(AdSdkStatus())
    val status: StateFlow<AdSdkStatus> = _status.asStateFlow()

    fun markSdkInitialized() {
        _status.value = _status.value.copy(sdkInitialized = true)
        preloadForConfig(latestConfig)
    }

    fun updateConfig(config: RemoteAppConfig) {
        latestConfig = config
        preloadForConfig(config)
    }

    fun preloadForConfig(config: RemoteAppConfig) {
        if (config.isAppOpenActive) {
            if (loadedAppOpenUnitId != config.appOpenAdUnitId) {
                appOpenAd = null
                _status.value = _status.value.copy(appOpenReady = false)
            }
            loadAppOpenAd(config.appOpenAdUnitId)
        } else {
            appOpenAd = null
            _status.value = _status.value.copy(
                appOpenReady = false,
                lastAppOpenMessage = "Disabled by Remote Config"
            )
        }

        if (config.isInterstitialActive) {
            if (loadedInterstitialUnitId != config.interstitialAdUnitId) {
                interstitialAd = null
                _status.value = _status.value.copy(interstitialReady = false)
            }
            loadInterstitialAd(config.interstitialAdUnitId)
        } else {
            interstitialAd = null
            _status.value = _status.value.copy(
                interstitialReady = false,
                lastInterstitialMessage = "Disabled by Remote Config"
            )
        }
    }

    private fun isAppOpenFresh(): Boolean {
        val elapsedMillis = Date().time - appOpenLoadTimeMillis
        val fourHoursMillis = 4L * 3600L * 1000L
        return elapsedMillis < fourHoursMillis
    }

    fun loadAppOpenAd(unitId: String) {
        if (unitId.isBlank() || isLoadingAppOpen || (appOpenAd != null && isAppOpenFresh() && loadedAppOpenUnitId == unitId)) {
            return
        }
        isLoadingAppOpen = true
        loadedAppOpenUnitId = unitId
        _status.value = _status.value.copy(lastAppOpenMessage = "Loading App Open Ad...")

        AppOpenAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMillis = Date().time
                    isLoadingAppOpen = false
                    _status.value = _status.value.copy(
                        appOpenReady = true,
                        lastAppOpenMessage = "App Open Ad ready"
                    )
                    Log.d(TAG, "AppOpenAd loaded for unit $unitId")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                    isLoadingAppOpen = false
                    _status.value = _status.value.copy(
                        appOpenReady = false,
                        lastAppOpenMessage = "No fill: ${loadAdError.message}"
                    )
                    Log.w(TAG, "AppOpenAd failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    fun showAppOpenAdIfAvailable(
        activity: Activity,
        config: RemoteAppConfig = latestConfig,
        ignoreCooldown: Boolean = false,
        onComplete: () -> Unit = {}
    ): Boolean {
        if (!config.isAppOpenActive || isShowingAppOpen || isShowingInterstitial) {
            onComplete()
            return false
        }
        val cooldownMillis = config.appOpenCooldownSeconds.coerceAtLeast(0) * 1000L
        if (!ignoreCooldown && lastAppOpenShownMillis > 0L && (System.currentTimeMillis() - lastAppOpenShownMillis) < cooldownMillis) {
            onComplete()
            return false
        }
        val ad = appOpenAd
        if (ad == null || !isAppOpenFresh()) {
            loadAppOpenAd(config.appOpenAdUnitId)
            onComplete()
            return false
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingAppOpen = false
                lastAppOpenShownMillis = System.currentTimeMillis()
                _status.value = _status.value.copy(
                    appOpenReady = false,
                    lastAppOpenMessage = "Dismissed · Reloading..."
                )
                loadAppOpenAd(config.appOpenAdUnitId)
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingAppOpen = false
                _status.value = _status.value.copy(
                    appOpenReady = false,
                    lastAppOpenMessage = "Show failed: ${adError.message}"
                )
                loadAppOpenAd(config.appOpenAdUnitId)
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAppOpen = true
            }
        }
        isShowingAppOpen = true
        ad.show(activity)
        return true
    }

    fun loadInterstitialAd(unitId: String) {
        if (unitId.isBlank() || isLoadingInterstitial || (interstitialAd != null && loadedInterstitialUnitId == unitId)) {
            return
        }
        isLoadingInterstitial = true
        loadedInterstitialUnitId = unitId
        _status.value = _status.value.copy(lastInterstitialMessage = "Loading Interstitial Ad...")

        InterstitialAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                    _status.value = _status.value.copy(
                        interstitialReady = true,
                        lastInterstitialMessage = "Interstitial Ad ready"
                    )
                    Log.d(TAG, "InterstitialAd loaded for unit $unitId")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                    isLoadingInterstitial = false
                    _status.value = _status.value.copy(
                        interstitialReady = false,
                        lastInterstitialMessage = "No fill: ${loadAdError.message}"
                    )
                    Log.w(TAG, "InterstitialAd failed to load: ${loadAdError.message}")
                }
            }
        )
    }

    fun showInterstitialIfAvailable(
        activity: Activity,
        config: RemoteAppConfig = latestConfig,
        ignoreCooldown: Boolean = false,
        onComplete: () -> Unit
    ): Boolean {
        if (!config.isInterstitialActive || isShowingInterstitial || isShowingAppOpen) {
            onComplete()
            return false
        }
        val cooldownMillis = config.interstitialCooldownSeconds.coerceAtLeast(0) * 1000L
        if (!ignoreCooldown && lastInterstitialShownMillis > 0L && (System.currentTimeMillis() - lastInterstitialShownMillis) < cooldownMillis) {
            onComplete()
            return false
        }
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitialAd(config.interstitialAdUnitId)
            onComplete()
            return false
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingInterstitial = false
                lastInterstitialShownMillis = System.currentTimeMillis()
                _status.value = _status.value.copy(
                    interstitialReady = false,
                    lastInterstitialMessage = "Dismissed · Reloading..."
                )
                loadInterstitialAd(config.interstitialAdUnitId)
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowingInterstitial = false
                _status.value = _status.value.copy(
                    interstitialReady = false,
                    lastInterstitialMessage = "Show failed: ${adError.message}"
                )
                loadInterstitialAd(config.interstitialAdUnitId)
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingInterstitial = true
            }
        }
        isShowingInterstitial = true
        ad.show(activity)
        return true
    }

    private companion object {
        const val TAG = "GoogleAdsController"
    }
}
