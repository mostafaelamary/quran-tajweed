package com.mostafaelamary.qurantajweed.ui.prayer

import android.content.Context
import androidx.lifecycle.ViewModel
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerMoment
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerSchedule
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerTimesCalculator
import com.mostafaelamary.qurantajweed.notifications.PrayerAlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PrayerUiState(
    val schedule: PrayerSchedule = PrayerTimesCalculator.forDate(LocalDate.now()),
    val next: PrayerMoment? = null,
    val remindersEnabled: Boolean = true,
    val exactAlarmsAllowed: Boolean = true,
    val message: String? = null,
)

@HiltViewModel
class PrayerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scheduler: PrayerAlarmScheduler,
) : ViewModel() {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(buildState())
    val state: StateFlow<PrayerUiState> = _state.asStateFlow()

    init {
        if (prefs.getBoolean(KEY_ENABLED, true)) {
            scheduler.scheduleUpcoming(enabled = true)
        }
    }

    fun toggleReminders(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        val scheduled = scheduler.scheduleUpcoming(enabled)
        _state.value = buildState().copy(
            remindersEnabled = enabled,
            message = if (enabled && !scheduler.canScheduleExact()) {
                "تم التشغيل، لكن الإشعار قد يتأخر لأن منبّهات المواعيد الدقيقة غير مسموحة للتطبيق"
            } else if (enabled) {
                "سُجّلت ${scheduled} صلاة قادمة"
            } else {
                null
            },
        )
    }

    fun refresh() {
        _state.value = buildState()
    }

    private fun buildState(): PrayerUiState {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val schedule = PrayerTimesCalculator.forDate(today)
        val now = LocalTime.now(zone)
        val next = schedule.prayers.firstOrNull { moment ->
            moment.hour > now.hour || (moment.hour == now.hour && moment.minute > now.minute)
        }
        return PrayerUiState(
            schedule = schedule,
            next = next,
            remindersEnabled = prefs.getBoolean(KEY_ENABLED, true),
            exactAlarmsAllowed = scheduler.canScheduleExact(),
        )
    }

    companion object {
        const val PREFS = "prayer_settings"
        const val KEY_ENABLED = "reminders_enabled"
    }
}
