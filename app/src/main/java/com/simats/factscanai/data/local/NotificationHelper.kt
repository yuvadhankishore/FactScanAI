package com.simats.factscanai.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.simats.factscanai.MainActivity
import com.simats.factscanai.R

object NotificationHelper {

    const val CHANNEL_FACTCHECK_ALERTS = "channel_factcheck_alerts"
    const val CHANNEL_BREAKING_HOAXES = "channel_breaking_hoaxes"

    private const val NOTIF_ID_VERIFICATION = 1001
    private const val NOTIF_ID_TEST = 1002
    private const val NOTIF_ID_HOAX = 1003

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            // 1. Fact-Check Verifications Channel (High Priority)
            val verificationChannel = NotificationChannel(
                CHANNEL_FACTCHECK_ALERTS,
                "Fact-Check Verifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time alerts when claims or articles are verified"
                enableLights(true)
                enableVibration(true)
            }

            // 2. Breaking Hoaxes Channel (Default Priority)
            val hoaxChannel = NotificationChannel(
                CHANNEL_BREAKING_HOAXES,
                "Trending Hoaxes & Disinformation Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "High-priority alerts for newly detected viral disinformation"
                enableLights(true)
            }

            notificationManager.createNotificationChannel(verificationChannel)
            notificationManager.createNotificationChannel(hoaxChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun sendVerificationNotification(
        context: Context,
        headline: String,
        verdict: String,
        confidence: Int,
        isReal: Boolean
    ) {
        if (!hasNotificationPermission(context)) return

        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isReal) {
            "Verified: LIKELY AUTHENTIC ($confidence%)"
        } else {
            "Warning: FAKE / MISLEADING CLAIM ($confidence%)"
        }

        val snippet = if (headline.length > 90) headline.take(90) + "..." else headline

        val builder = NotificationCompat.Builder(context, CHANNEL_FACTCHECK_ALERTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(snippet)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$snippet\n\nVerdict: $verdict (Confidence: $confidence%). Tap to review detailed AI evidence and citations."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_VERIFICATION, builder.build())
        } catch (_: SecurityException) {}
    }

    fun sendTestNotification(context: Context) {
        if (!hasNotificationPermission(context)) return

        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_FACTCHECK_ALERTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("FactScan AI Notifications Active")
            .setContentText("Notification access granted! You will receive instant alerts for verified claims.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Notification access is active. FactScan AI will alert you when long-running text/PDF/URL verifications complete and when viral hoaxes are debunked."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_TEST, builder.build())
        } catch (_: SecurityException) {}
    }

    fun sendTrendingHoaxAlert(
        context: Context,
        headline: String,
        category: String
    ) {
        if (!hasNotificationPermission(context)) return

        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_BREAKING_HOAXES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Viral Hoax Debunked [$category]")
            .setContentText(headline)
            .setStyle(NotificationCompat.BigTextStyle().bigText("New viral claim debunked: \"$headline\". Tap to review fact-check rationale."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_HOAX, builder.build())
        } catch (_: SecurityException) {}
    }
}

