package com.mostafaelamary.qurantajweed.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mostafaelamary.qurantajweed.domain.prayer.Prayer
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerMoment
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerTimesCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * يجدول إشعاراً في وقت كل صلاة باستخدام AlarmManager الدقيق.
 *
 * المواقيت تُحسب على الجهاز (هيئة المساحة المصرية) ثم يُضبط منبّه دقيق لكل صلاة
 * في اليوم ويوم الغد، لأن أندرويد يقيّد عدد المنبّهات ويوقفها أحياناً بعد إعادة
 * التشغيل، فيُعاد الجدولة عند كل فتح للتطبيق وعند إعادة تشغيل الجهاز.
 */
@Singleton
class PrayerAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExact(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return alarmManager?.canScheduleExactAlarms() == true
    }

    /** يضبط منبّهات اليوم والغد. يعيد عدد المنبّهات التي ضُبطت. */
    fun scheduleUpcoming(enabled: Boolean): Int {
        cancelAll()
        if (!enabled) return 0
        var scheduled = 0
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        listOf(today, today.plusDays(1)).forEach { date ->
            val schedule = PrayerTimesCalculator.forDate(date)
            schedule.prayers.forEach { moment ->
                if (scheduleOne(date, moment, zone)) scheduled++
            }
        }
        return scheduled
    }

    private fun scheduleOne(date: LocalDate, moment: PrayerMoment, zone: ZoneId): Boolean {
        val trigger = ZonedDateTime.of(
            date.year, date.monthValue, date.dayOfMonth,
            moment.hour, moment.minute, 0, 0, zone,
        )
        if (!trigger.isAfter(ZonedDateTime.now(zone))) return false

        val manager = alarmManager ?: return false
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER, moment.prayer.name)
            putExtra(PrayerAlarmReceiver.EXTRA_TIME, moment.label)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            moment.prayer.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return try {
            if (canScheduleExact()) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toInstant().toEpochMilli(), pending)
            } else {
                // بلا إذن المنبّهات الدقيقة يبقى الإشعار ممكناً لكنه قد يتأخر.
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toInstant().toEpochMilli(), pending)
            }
            true
        } catch (security: SecurityException) {
            false
        }
    }

    fun cancelAll() {
        val manager = alarmManager ?: return
        Prayer.entries.forEach { prayer ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_PRAYER
            }
            val pending = PendingIntent.getBroadcast(
                context,
                prayer.ordinal,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            manager.cancel(pending)
        }
    }
}
