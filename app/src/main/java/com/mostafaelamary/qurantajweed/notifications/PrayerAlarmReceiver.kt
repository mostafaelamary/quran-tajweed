package com.mostafaelamary.qurantajweed.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mostafaelamary.qurantajweed.MainActivity
import com.mostafaelamary.qurantajweed.R
import com.mostafaelamary.qurantajweed.domain.prayer.Prayer

/** يستقبل منبّه الصلاة، ينشر الإشعار، ويعيد جدولة اليوم التالي. */
class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER)
        val time = intent.getStringExtra(EXTRA_TIME).orEmpty()
        val prayer = Prayer.entries.firstOrNull { it.name == prayerName } ?: Prayer.DHUHR

        ensureChannel(context)
        if (notificationsAllowed(context)) {
            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val text = if (time.isEmpty()) "حان الآن وقت صلاة ${prayer.arabicLabel}" else "حان الآن وقت صلاة ${prayer.arabicLabel} ($time)"
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("الصلاة")
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            try {
                NotificationManagerCompat.from(context).notify(prayer.ordinal + 1400, notification)
            } catch (_: SecurityException) {
            }
        }

        // إعادة ضبط منبّهات الغد بعد كل صلاة، حتى لا تتوقف السلسلة.
        PrayerAlarmScheduler(context).scheduleUpcoming(enabled = true)
    }

    companion object {
        const val ACTION_PRAYER = "com.mostafaelamary.qurantajweed.PRAYER_ALARM"
        const val EXTRA_PRAYER = "prayer"
        const val EXTRA_TIME = "time"
        const val CHANNEL_ID = "prayer_times"

        fun notificationsAllowed(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "مواقيت الصلاة", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "إشعار عند دخول وقت كل صلاة"
                }
            )
        }
    }
}
