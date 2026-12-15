package com.example.data.notification

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.location.AppLocationManager
import com.example.data.podcast.PodcastRefreshWorker
import com.example.data.ramadan.RamadanDailyRefreshWorker
import com.example.data.ramadan.RamadanRepository
import com.example.data.repository.PrayerCalculator

class PrayerBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val supportedActions = buildSet {
            add(Intent.ACTION_BOOT_COMPLETED)
            add(Intent.ACTION_MY_PACKAGE_REPLACED)
            add(Intent.ACTION_TIME_CHANGED)
            add(Intent.ACTION_TIMEZONE_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
            }
        }
        if (action !in supportedActions) return

        val appCtx = context.applicationContext ?: context
        runCatching { AppLocationManager.init(appCtx) }
        runCatching { PrayerCalculator.init(appCtx) }
        runCatching { PrayerNotificationManager.init(appCtx) }
        runCatching {
            PrayerNotificationManager.rescheduleAllAlarms(
                context = appCtx,
                reason = "system_event:$action"
            )
        }
        runCatching { DailyReminderScheduler.rescheduleAll(appCtx) }
        runCatching { RamadanRepository.init(appCtx) }
        runCatching {
            RamadanRepository.rescheduleAlarmsOfflineFallback(
                context = appCtx,
                reason = "system_event:$action"
            )
        }
        runCatching { RamadanDailyRefreshWorker.schedulePeriodicRefresh(appCtx) }
        runCatching { PodcastRefreshWorker.schedulePeriodicRefresh(appCtx) }
    }
}
