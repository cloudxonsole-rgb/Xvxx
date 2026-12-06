package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log

data class EnqueueResult(
    val downloadId: Long?,
    val derivedTitle: String,
    val format: String,
    val estimatedSizeMb: Long,
    val enqueuedInSystem: Boolean
)

object VideoDownloadHelper {
    private const val TAG = "VideoDownloadHelper"

    fun enqueueDownload(
        context: Context,
        rawUrl: String,
        quality: String,
        wifiOnly: Boolean
    ): EnqueueResult {
        val cleanUrl = ChromeTabLauncher.sanitizeUrl(rawUrl)
        val uri = Uri.parse(cleanUrl)
        val lastSegment = uri.lastPathSegment
            ?.substringBefore("?")
            ?.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            ?.take(80)
            .orEmpty()

        val isAudio = quality.contains("MP3", ignoreCase = true)
        val format = when {
            isAudio -> "MP3"
            lastSegment.endsWith(".webm", ignoreCase = true) -> "WEBM"
            lastSegment.endsWith(".mkv", ignoreCase = true) -> "MKV"
            else -> "MP4"
        }

        val derivedTitle = if (lastSegment.isNotBlank() && lastSegment.contains(".")) {
            lastSegment.substringBeforeLast(".").replace("_", " ").replace("-", " ")
                .ifBlank { "VidPulse Media" }
        } else {
            val host = uri.host?.removePrefix("www.") ?: "Web Video"
            "Video from $host"
        }

        val fileName = "${derivedTitle.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40)}_${System.currentTimeMillis()}.${format.lowercase()}"
        val estimatedMb = when {
            quality.contains("4K", ignoreCase = true) -> 185L
            quality.contains("1080", ignoreCase = true) -> 68L
            quality.contains("720", ignoreCase = true) -> 34L
            quality.contains("480", ignoreCase = true) -> 18L
            else -> 6L
        }

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        if (downloadManager == null) {
            return EnqueueResult(null, derivedTitle, format, estimatedMb, false)
        }

        return try {
            val request = DownloadManager.Request(uri).apply {
                setTitle(derivedTitle)
                setDescription("VidPulse · $quality ($format)")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(!wifiOnly)
                setAllowedOverRoaming(false)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "VidPulse/$fileName")
            }
            val systemId = downloadManager.enqueue(request)
            EnqueueResult(systemId, derivedTitle, format, estimatedMb, true)
        } catch (e: Exception) {
            Log.w(TAG, "DownloadManager enqueue failed for $cleanUrl: ${e.message}")
            EnqueueResult(null, derivedTitle, format, estimatedMb, false)
        }
    }
}
