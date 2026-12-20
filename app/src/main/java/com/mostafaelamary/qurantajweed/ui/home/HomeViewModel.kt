package com.mostafaelamary.qurantajweed.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.core.HijriDate
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.playback.PlayerState
import com.mostafaelamary.qurantajweed.playback.QuranPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** بطاقة «آخر موضع قراءة»: السورة والآية ونصها ونسبة إتمام السورة. */
data class LastPositionUi(
    val surah: Int = 1,
    val surahName: String = "",
    val ayah: Int = 1,
    val ayahCount: Int = 0,
    val text: String = "",
    val wordIndex: Int? = null,
    val juz: Int = 1,
    val page: Int = 1,
) {
    val surahPercent: Int
        get() = if (ayahCount > 0) ((ayah.toFloat() / ayahCount) * 100).toInt().coerceIn(0, 100) else 0
}

data class HomeUiState(
    val greeting: String = "السلام عليكم",
    val hijriDate: String = HijriDate.todayLabel(),
    val lastPosition: LastPositionUi = LastPositionUi(),
    val streakDays: Int = 0,
    val goalVerses: Int = 12,
    val versesToday: Int = 0,
    val dueCount: Int = 0,
    val memorizedVerses: Int = 0,
    val loading: Boolean = true,
) {
    val goalPercent: Int
        get() = if (goalVerses > 0) {
            ((versesToday.toFloat() / goalVerses) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val hifzRepository: HifzRepository,
    private val settingsRepository: SettingsRepository,
    private val player: QuranPlayer,
) : ViewModel() {

    private val lastPosition = MutableStateFlow(LastPositionUi())

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                lastPosition.value = loadLastPosition(settings)
            }
        }
        viewModelScope.launch {
            player.state.collect { state -> applyPlayback(state) }
        }
    }

    private suspend fun loadLastPosition(settings: UserSettings): LastPositionUi {
        val surah = quranRepository.surah(settings.lastSurah)
        val ayah = quranRepository.ayah(settings.lastSurah, settings.lastAyah)
        return LastPositionUi(
            surah = settings.lastSurah,
            surahName = surah?.name ?: "",
            ayah = settings.lastAyah,
            ayahCount = surah?.ayahCount ?: 0,
            text = ayah?.text ?: "",
            wordIndex = 0,
            juz = ayah?.juz ?: 1,
            page = ayah?.page ?: 1,
        )
    }

    /** إن كان التشغيل جارياً على الآية نفسها، تُبرز الكلمة الجارية في نص المعاينة. */
    private fun applyPlayback(state: PlayerState) {
        val current = lastPosition.value
        if (!state.isPlaying || state.surah != current.surah || state.currentAyah != current.ayah) return
        val words = current.text.split(' ').count { it.isNotBlank() }
        if (words <= 0) return
        val index = (state.progress * words).toInt().coerceIn(0, words - 1)
        lastPosition.value = current.copy(wordIndex = index)
    }

    val state: StateFlow<HomeUiState> = combine(
        lastPosition,
        hifzRepository.stats(),
        hifzRepository.todayVerses(),
        settingsRepository.settings.map { it.dailyGoalVerses },
    ) { last, stats, todayVerses, goal ->
        HomeUiState(
            lastPosition = last,
            streakDays = stats.streakDays,
            goalVerses = goal,
            versesToday = todayVerses,
            dueCount = stats.dueToday,
            memorizedVerses = stats.memorizedVerses,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
