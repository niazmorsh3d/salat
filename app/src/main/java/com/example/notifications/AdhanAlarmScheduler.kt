package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.UserSettings
import com.example.domain.astronomy.PrayerTimeCalculator
import com.example.domain.model.PrayerType
import java.util.Calendar
import java.util.TimeZone

object AdhanAlarmScheduler {

    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_IS_REMINDER = "extra_is_reminder"
    const val EXTRA_REMINDER_MINUTES = "extra_reminder_minutes"

    fun scheduleUpcoming(context: Context, settings: UserSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val tz = TimeZone.getTimeZone(settings.location.timeZoneId)
        val now = System.currentTimeMillis()

        // Cancel existing alarms first to avoid stale triggers when settings/location change
        cancelAll(context, alarmManager)

        // Schedule next 48 hours (today + tomorrow) for all enabled prayers
        for (dayOffset in 0..1) {
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val schedule = PrayerTimeCalculator.calculateForDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
                latitude = settings.location.latitude,
                longitude = settings.location.longitude,
                timeZone = tz,
                method = settings.calculationMethod,
                juristicMethod = settings.juristicMethod,
                highLatitudeRule = settings.highLatitudeRule
            )

            PrayerType.entries.forEach { prayer ->
                if (prayer !in settings.enabledNotifications) return@forEach
                val triggerAt = schedule.timeFor(prayer)

                if (triggerAt > now + 5_000L) {
                    val reqCode = dayOffset * 100 + prayer.ordinal * 2
                    scheduleExactOrInexact(
                        context = context,
                        alarmManager = alarmManager,
                        requestCode = reqCode,
                        triggerAtMillis = triggerAt,
                        prayer = prayer,
                        isReminder = false,
                        reminderMinutes = 0
                    )
                }

                if (settings.reminderMinutesBefore > 0) {
                    val reminderTriggerAt = triggerAt - settings.reminderMinutesBefore * 60_000L
                    if (reminderTriggerAt > now + 5_000L) {
                        val reqCode = dayOffset * 100 + prayer.ordinal * 2 + 1
                        scheduleExactOrInexact(
                            context = context,
                            alarmManager = alarmManager,
                            requestCode = reqCode,
                            triggerAtMillis = reminderTriggerAt,
                            prayer = prayer,
                            isReminder = true,
                            reminderMinutes = settings.reminderMinutesBefore
                        )
                    }
                }
            }
        }
    }

    private fun scheduleExactOrInexact(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        prayer: PrayerType,
        isReminder: Boolean,
        reminderMinutes: Int
    ) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, prayer.id)
            putExtra(EXTRA_IS_REMINDER, isReminder)
            putExtra(EXTRA_REMINDER_MINUTES, reminderMinutes)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                alarmManager.canScheduleExactAlarms()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }

        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } catch (_: Exception) {
            }
        } catch (_: Exception) {
        }
    }

    private fun cancelAll(context: Context, alarmManager: AlarmManager) {
        for (dayOffset in 0..1) {
            PrayerType.entries.forEach { prayer ->
                listOf(
                    dayOffset * 100 + prayer.ordinal * 2,
                    dayOffset * 100 + prayer.ordinal * 2 + 1
                ).forEach { reqCode ->
                    val intent = Intent(context, AdhanAlarmReceiver::class.java)
                    val pi = PendingIntent.getBroadcast(
                        context,
                        reqCode,
                        intent,
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                    )
                    if (pi != null) {
                        alarmManager.cancel(pi)
                        pi.cancel()
                    }
                }
            }
        }
    }
}
