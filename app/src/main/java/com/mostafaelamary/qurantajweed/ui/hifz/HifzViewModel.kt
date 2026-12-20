package com.mostafaelamary.qurantajweed.ui.hifz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.repo.HifzOverview
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HifzViewModel @Inject constructor(
    private val repository: HifzRepository,
    private val quranRepository: QuranRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    val overview: StateFlow<HifzOverview> = repository.overview().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HifzOverview(),
    )

    val surahs: StateFlow<List<Surah>> = quranRepository.surahs().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun savePlan(
        startSurah: Int,
        versesPerDay: Int,
        reminderEnabled: Boolean,
        hour: Int,
        minute: Int,
    ) {
        viewModelScope.launch {
            repository.savePlan(
                startSurah = startSurah,
                startAyah = 1,
                versesPerDay = versesPerDay,
                reminderEnabled = reminderEnabled,
                reminderHour = hour,
                reminderMinute = minute,
            )
            scheduler.schedule(reminderEnabled, hour, minute)
            _message.value = "تم حفظ الخطة"
        }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminder(enabled, hour, minute)
            scheduler.schedule(enabled, hour, minute)
            _message.value = if (enabled) "تم تفعيل التذكير اليومي" else "تم إيقاف التذكير"
        }
    }

    fun completeToday() {
        viewModelScope.launch {
            val added = repository.completeTodayAssignment()
            _message.value = if (added > 0) {
                "تم تسجيل $added آية للحفظ، وستظهر للمراجعة غداً"
            } else {
                "لا يوجد مقطع جديد اليوم"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
