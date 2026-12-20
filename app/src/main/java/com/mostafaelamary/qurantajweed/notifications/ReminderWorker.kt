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
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mostafaelamary.qurantajweed.MainActivity
import com.mostafaelamary.qurantajweed.R
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * عامل التذكير اليومي: يفحص ما هو مستحق اليوم، ولا يرسل شيئاً إن لم يكن هناك
 * ما يستحق التذكير (لا إزعاج بلا داعٍ).
 */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: HifzRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val (dueCount, assignment) = repository.reminderContent()
        if (dueCount == 0 && assignment == null) return Result.success()
        if (!notificationsAllowed(applicationContext)) return Result.success()

        ensureChannel(applicationContext)

        val title = "ورد اليوم من القرآن"
        val body = when {
            dueCount > 0 && assignment != null ->
                "${ArabicDigits.toArabic(dueCount)} آية للمراجعة، ومقطع جديد من " +
                    "${ArabicDigits.toArabic(assignment.verseCount)} آيات"
            dueCount > 0 ->
                "لديك ${ArabicDigits.toArabic(dueCount)} آية مستحقة للمراجعة"
            else ->
                "مقطع الحفظ اليوم جاهز: ${ArabicDigits.toArabic(assignment?.verseCount ?: 0)} آيات"
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        return try {
            // معرّف ثابت: تذكير واحد في اليوم يحلّ محل السابق بدل أن يتراكم
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
            Result.success()
        } catch (security: SecurityException) {
            Result.success()
        }
    }

    companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val NOTIFICATION_ID = 1201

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
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تذكير الورد اليومي",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "تذكير واحد يومياً بموعد المراجعة ومقطع الحفظ الجديد"
            }
            manager.createNotificationChannel(channel)
        }
    }
}
