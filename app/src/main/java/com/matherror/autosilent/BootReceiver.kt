package com.matherror.autosilent

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.matherror.autosilent.repository.PrayerPeriodRepository

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule all prayer period alarms after device reboot
            val repository = PrayerPeriodRepository(context)
            val periods = repository.loadPrayerPeriods()

            val alarmScheduler = AlarmScheduler(context)
            alarmScheduler.scheduleAllPrayerPeriods(periods)
        }
    }
}