package com.mostafaelamary.qurantajweed.notifications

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
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mostafaelamary.qurantajweed.MainActivity
import com.mostafaelamary.qurantajweed.R

/**
 * ينشر التذكير التالي في الدورة (آية ← ذكر ← صلاة على النبي) ثم يقدّم المؤشر
 * المحفوظ في تفضيلات بسيطة، فلا يتكرر نفس النص مرتين متتاليتين.
 */
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!notificationsAllowed(applicationContext)) return Result.success()
        ensureChannel(applicationContext)

        val prefs = applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val index = prefs.getInt(KEY_INDEX, 0)
        val item = ReminderContent.itemAt(index)
        prefs.edit().putInt(KEY_INDEX, ReminderContent.nextIndex(index)).apply()

        val title = when (item.kind) {
            ReminderKind.AYAH -> "آية"
            ReminderKind.DHIKR -> "ذكر"
            ReminderKind.SALAWAT -> "الصلاة على النبي ﷺ"
        }
        val body = if (item.reference.isEmpty()) item.text else "${item.text}\n(${item.reference})"

        val pending = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(item.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        return try {
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
            Result.success()
        } catch (security: SecurityException) {
            Result.success()
        }
    }

    companion object {
        const val CHANNEL_ID = "reminder_half_hour"
        const val NOTIFICATION_ID = 1301
        const val PREFS = "reminder_rotation"
        const val KEY_INDEX = "index"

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
                NotificationChannel(
                    CHANNEL_ID,
                    "تذكير كل نصف ساعة",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = "آية أو ذكر أو صلاة على النبي ﷺ كل نصف ساعة" }
            )
        }
    }
}
