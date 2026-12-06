package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.util.Log
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent

object ChromeTabLauncher {
    private const val TAG = "ChromeTabLauncher"

    fun sanitizeUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return "https://www.google.com"
        return when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
    }

    fun openUrl(context: Context, rawUrl: String): Boolean {
        val safeUrl = sanitizeUrl(rawUrl)
        val uri = Uri.parse(safeUrl)
        val darkColors = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(Color.parseColor("#121726"))
            .setSecondaryToolbarColor(Color.parseColor("#0B0E17"))
            .setNavigationBarColor(Color.parseColor("#0B0E17"))
            .build()

        val customTabsIntent = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(darkColors)
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_ON)
            .build()

        // Prefer Google Chrome when installed for true native Chrome Custom Tabs experience
        val chromePkg = "com.android.chrome"
        val isChromeAvailable = try {
            context.packageManager.getPackageInfo(chromePkg, 0)
            true
        } catch (_: Exception) {
            false
        }
        if (isChromeAvailable) {
            customTabsIntent.intent.setPackage(chromePkg)
        }

        return try {
            customTabsIntent.launchUrl(context, uri)
            true
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Chrome Custom Tabs unavailable, falling back to default browser", e)
            try {
                val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (ex: Exception) {
                Log.e(TAG, "Failed to open URL: $safeUrl", ex)
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Custom Tab for $safeUrl", e)
            false
        }
    }
}
