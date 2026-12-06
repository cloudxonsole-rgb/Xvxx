package com.example

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.ads.GoogleAdsController
import com.google.android.gms.ads.MobileAds

class VidPulseApplication : Application(), Application.ActivityLifecycleCallbacks {

    lateinit var adsController: GoogleAdsController
        private set

    private var activeActivityCount = 0
    private var isReturningFromBackground = false

    override fun onCreate() {
        super.onCreate()
        adsController = GoogleAdsController(this)
        registerActivityLifecycleCallbacks(this)

        MobileAds.initialize(this) {
            adsController.markSdkInitialized()
        }
    }

    override fun onActivityStarted(activity: Activity) {
        if (activeActivityCount == 0 && isReturningFromBackground) {
            adsController.showAppOpenAdIfAvailable(activity)
            isReturningFromBackground = false
        }
        activeActivityCount += 1
    }

    override fun onActivityStopped(activity: Activity) {
        activeActivityCount = (activeActivityCount - 1).coerceAtLeast(0)
        if (activeActivityCount == 0) {
            isReturningFromBackground = true
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
