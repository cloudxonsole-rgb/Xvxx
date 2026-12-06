package com.example.fcm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FcmManager {
    const val CHANNEL_ID = "xvx_fcm_channel"
    const val EXTRA_FCM_URL = "extra_fcm_url"
    private const val TAG = "FcmManager"

    private val _fcmToken = MutableStateFlow<String?>(null)
    val fcmToken: StateFlow<String?> = _fcmToken.asStateFlow()

    private val _subscribedTopic = MutableStateFlow<String?>(null)
    val subscribedTopic: StateFlow<String?> = _subscribedTopic.asStateFlow()

    fun isNotificationPermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Video Alerts & Updates",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Firebase Cloud Messaging alerts and remote update notifications"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun updateToken(token: String?) {
        if (!token.isNullOrBlank()) {
            _fcmToken.value = token
        }
    }

    fun refreshToken() {
        try {
            Firebase.messaging.token
                .addOnSuccessListener { token ->
                    _fcmToken.value = token
                    Log.d(TAG, "FCM token ready")
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Failed to fetch FCM token: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(TAG, "FCM unavailable: ${e.message}")
        }
    }

    fun subscribeToTopic(topic: String) {
        val cleanTopic = topic.trim().replace(Regex("[^a-zA-Z0-9-_.~%]"), "")
        if (cleanTopic.isEmpty() || _subscribedTopic.value == cleanTopic) return
        try {
            Firebase.messaging.subscribeToTopic(cleanTopic)
                .addOnSuccessListener {
                    _subscribedTopic.value = cleanTopic
                    Log.d(TAG, "Subscribed to FCM topic: $cleanTopic")
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Failed to subscribe to FCM topic $cleanTopic: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(TAG, "FCM topic subscription error: ${e.message}")
        }
    }
}

class AppFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FcmManager.updateToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        FcmManager.ensureNotificationChannel(this)

        if (!FcmManager.isNotificationPermissionGranted(this)) {
            return
        }

        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "New video update is available."
        val targetUrl = message.data["url"]?.trim()

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!targetUrl.isNullOrBlank()) {
                putExtra(FcmManager.EXTRA_FCM_URL, targetUrl)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, FcmManager.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(this)
                .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
        } catch (e: SecurityException) {
            Log.w("AppFcmService", "Missing POST_NOTIFICATIONS permission: ${e.message}")
        }
    }
}
