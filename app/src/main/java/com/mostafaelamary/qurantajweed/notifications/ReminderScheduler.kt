package com.mostafaelamary.qurantajweed.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * تذكير كل نصف ساعة: آية أو ذكر أو صلاة على النبي ﷺ، بالتبادل.
 *
 * WorkManager لا يضمن دقة اللحظة: أندرويد يجمّع المهام ويؤجلها في وضع توفير
 * الطاقة، وقد يتأخر التذكير دقائق. لذلك لا يُستخدم لمواقيت الصلاة (تلك على
 * AlarmManager الدقيق)، بل للتذكير الدوري الذي يتحمل التأخير.
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun schedule(enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(INTERVAL_MINUTES, TimeUnit.MINUTES)
            .addTag(WORK_NAME)
            .build()
        workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    companion object {
        const val WORK_NAME = "half_hour_reminder"
        const val INTERVAL_MINUTES = 30L
    }
}
