package com.mostafaelamary.qurantajweed.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** بعد إعادة تشغيل الجهاز تُفقد منبّهات الصلاة، فتُعاد جدولتها هنا. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        PrayerAlarmScheduler(context).scheduleUpcoming(enabled = true)
    }
}
