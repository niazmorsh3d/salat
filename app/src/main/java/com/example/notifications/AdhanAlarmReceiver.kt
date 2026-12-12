package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.UserPreferencesRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(AdhanAlarmScheduler.EXTRA_PRAYER_ID) ?: return
        val prayer = PrayerType.entries.find { it.id == prayerId } ?: return
        val isReminder = intent.getBooleanExtra(AdhanAlarmScheduler.EXTRA_IS_REMINDER, false)
        val reminderMinutes = intent.getIntExtra(AdhanAlarmScheduler.EXTRA_REMINDER_MINUTES, 0)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = UserPreferencesRepository(context.applicationContext)
                val settings = repo.settingsFlow.first()
                val cityName = if (settings.language == AppLanguage.BENGALI) {
                    settings.location.nameBn
                } else {
                    settings.location.nameEn
                }
                AdhanNotificationHelper.showAdhanNotification(
                    context = context.applicationContext,
                    prayer = prayer,
                    cityName = cityName,
                    language = settings.language,
                    playSound = settings.adhanSoundEnabled,
                    isReminder = isReminder,
                    reminderMinutes = reminderMinutes
                )
                AdhanAlarmScheduler.scheduleUpcoming(context.applicationContext, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
