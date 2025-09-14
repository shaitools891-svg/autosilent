package com.matherror.autosilent

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.matherror.autosilent.model.PrayerPeriod
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedulePrayerPeriod(period: PrayerPeriod) {
        if (!period.enabled) return

        val now = LocalDateTime.now()
        val today = now.toLocalDate()

        // Schedule start time
        var startDateTime = LocalDateTime.of(today, period.startTime)
        if (startDateTime.isBefore(now)) {
            startDateTime = startDateTime.plusDays(1)
        }

        // Schedule end time
        var endDateTime = LocalDateTime.of(today, period.endTime)
        if (endDateTime.isBefore(now)) {
            endDateTime = endDateTime.plusDays(1)
        }

        // If end time is before start time, it means it spans midnight
        if (period.endTime.isBefore(period.startTime)) {
            endDateTime = endDateTime.plusDays(1)
        }

        scheduleAlarm(startDateTime, period, "START_SILENT")
        scheduleAlarm(endDateTime, period, "END_SILENT")
    }

    fun cancelPrayerPeriod(period: PrayerPeriod) {
        cancelAlarm(period, "START_SILENT")
        cancelAlarm(period, "END_SILENT")
    }

    private fun scheduleAlarm(dateTime: LocalDateTime, period: PrayerPeriod, action: String) {
        val intent = Intent(context, SilentModeReceiver::class.java).apply {
            putExtra("action", action)
            putExtra("period_name", period.name)
        }

        val requestCode = getRequestCode(period.id, action)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    private fun cancelAlarm(period: PrayerPeriod, action: String) {
        val intent = Intent(context, SilentModeReceiver::class.java)
        val requestCode = getRequestCode(period.id, action)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }

    private fun getRequestCode(periodId: Int, action: String): Int {
        return periodId * 100 + if (action == "START_SILENT") 1 else 2
    }

    fun scheduleAllPrayerPeriods(periods: List<PrayerPeriod>) {
        android.util.Log.d("AlarmScheduler", "Scheduling ${periods.size} prayer periods")
        periods.forEach { period ->
            android.util.Log.d("AlarmScheduler", "Period ${period.name}: enabled=${period.enabled}, start=${period.startTime}, end=${period.endTime}")
            if (period.enabled) {
                schedulePrayerPeriod(period)
            } else {
                cancelPrayerPeriod(period)
            }
        }
    }
}