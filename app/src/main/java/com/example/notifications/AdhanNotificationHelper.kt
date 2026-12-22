package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerType
import com.example.ui.strings.AppStrings

object AdhanNotificationHelper {

    const val ADHAN_CHANNEL_ID = "adhan_channel_chime_v1"
    const val SILENT_CHANNEL_ID = "adhan_channel_silent_v1"
    const val REMINDER_CHANNEL_ID = "pre_prayer_reminder_v1"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        try {
            val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.adhan_chime}")
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .build()

            val adhanChannel = NotificationChannel(
                ADHAN_CHANNEL_ID,
                context.getString(R.string.adhan_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.adhan_channel_description)
                setSound(soundUri, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 350, 200, 350)
            }

            val silentChannel = NotificationChannel(
                SILENT_CHANNEL_ID,
                "${context.getString(R.string.adhan_channel_name)} (Silent)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                setSound(null, null)
                enableVibration(true)
            }

            val reminderChannel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.reminder_channel_description)
            }

            nm.createNotificationChannel(adhanChannel)
            nm.createNotificationChannel(silentChannel)
            nm.createNotificationChannel(reminderChannel)
        } catch (_: Exception) {
        }
    }

    fun showAdhanNotification(
        context: Context,
        prayer: PrayerType,
        cityName: String,
        language: AppLanguage,
        playSound: Boolean,
        isReminder: Boolean = false,
        reminderMinutes: Int = 0
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureChannels(context)

        val channelId = when {
            isReminder -> REMINDER_CHANNEL_ID
            playSound -> ADHAN_CHANNEL_ID
            else -> SILENT_CHANNEL_ID
        }

        val title = if (isReminder) {
            AppStrings.reminderNotifTitle(prayer, reminderMinutes, language)
        } else {
            AppStrings.adhanNotifTitle(prayer, language)
        }

        val body = if (isReminder) {
            AppStrings.reminderNotifBody(cityName, language)
        } else {
            AppStrings.adhanNotifBody(prayer, cityName, language)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            prayer.ordinal + if (isReminder) 100 else 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (isReminder) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notifId = 4000 + prayer.ordinal * 2 + if (isReminder) 1 else 0
        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}
