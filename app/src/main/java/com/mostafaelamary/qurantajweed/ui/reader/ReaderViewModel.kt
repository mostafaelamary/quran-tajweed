package com.mostafaelamary.qurantajweed.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.local.QuranSeeder
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.domain.playback.PlaybackPlanBuilder
import com.mostafaelamary.qurantajweed.playback.PlayerState
import com.mostafaelamary.qurantajweed.playback.QuranPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReaderUiState(
    val surah: Surah? = null,
    val ayahs: List<Ayah> = emptyList(),
    val basmala: String? = null,
    val loading: Boolean = true,
    val fontSizeSp: Int = UserSettings.DEFAULT_FONT_SIZE,
    val repeatPerAyah: Int = 1,
    val speed: Float = 1f,
    val reciter: Reciter = ReciterCatalog.DEFAULT,
    val player: PlayerState = PlayerState(),
    val selectionStart: Int? = null,
    val selectionEnd: Int? = null,
    val loopRange: Boolean = false,
    val initialAyah: Int = 0,
) {
    val currentAyah: Int get() = player.currentAyah
}

private data class Selection(val start: Int? = null, val end: Int? = null)

private data class Meta(
    val surah: Surah?,
    val basmala: String?,
    val selection: Selection,
)

private data class PlanSpec(val from: Int, val to: Int, val loop: Boolean)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val repository: QuranRepository,
    private val settingsRepository: SettingsRepository,
    private val player: QuranPlayer,
    private val seeder: QuranSeeder,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val surahIndex: Int = savedStateHandle.get<Int>(ARG_SURAH) ?: 1
    private val initialAyah: Int = savedStateHandle.get<Int>(ARG_AYAH) ?: 0

    private val surahFlow = MutableStateFlow<Surah?>(null)
    private val basmalaFlow = MutableStateFlow<String?>(null)
    private val selectionFlow = MutableStateFlow(Selection())
    private val settingsCache = MutableStateFlow(UserSettings())

    private var currentSpec: PlanSpec? = null

    private val meta = combine(surahFlow, basmalaFlow, selectionFlow) { surah, basmala, selection ->
        Meta(surah = surah, basmala = basmala, selection = selection)
    }

    val state: StateFlow<ReaderUiState> = combine(
        repository.ayahsOfSurah(surahIndex),
        settingsRepository.settings,
        player.state,
        meta,
    ) { ayahs, settings, playerState, metaState ->
        ReaderUiState(
            surah = metaState.surah,
            ayahs = ayahs,
            basmala = metaState.basmala,
            loading = ayahs.isEmpty(),
            fontSizeSp = settings.fontSizeSp,
            repeatPerAyah = settings.repeatPerAyah,
            speed = settings.playbackSpeed,
            reciter = ReciterCatalog.byId(settings.reciterId),
            player = playerState,
            selectionStart = metaState.selection.start,
            selectionEnd = metaState.selection.end,
            loopRange = playerState.loopRange,
            initialAyah = initialAyah,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReaderUiState(initialAyah = initialAyah),
    )

    init {
        viewModelScope.launch { settingsRepository.settings.collect { settingsCache.value = it } }
        viewModelScope.launch {
            seeder.seedIfNeeded()
            surahFlow.value = repository.surah(surahIndex)
            if (surahIndex != 1 && surahIndex != 9) {
                basmalaFlow.value = repository.ayah(1, 1)?.text
            }
        }
    }

    /** نقرة على آية: تشغيلها، أو إتمام المقطع إن كان بدؤه محدداً. */
    fun onAyahTap(ayah: Int) {
        val selection = selectionFlow.value
        val start = selection.start
        if (start != null && selection.end == null) {
            val from = minOf(start, ayah)
            val to = maxOf(start, ayah)
            selectionFlow.value = Selection(from, to)
            playRange(from, to, loop = false)
        } else {
            selectionFlow.value = Selection()
            playRange(ayah, ayah, loop = false)
        }
    }

    /** ضغط مطوّل: بداية تحديد مقطع. */
    fun onAyahLongPress(ayah: Int) {
        selectionFlow.value = Selection(start = ayah, end = null)
    }

    fun clearSelection() {
        selectionFlow.value = Selection()
    }

    fun togglePlayPause() = player.togglePlayPause()

    fun next() = player.playNext()

    fun previous() = player.playPrevious()

    fun cycleRepeat() {
        val current = settingsCache.value.repeatPerAyah
        val next = when (current) {
            1 -> 2
            2 -> 3
            3 -> 5
            else -> 1
        }
        viewModelScope.launch {
            settingsRepository.setRepeatPerAyah(next)
            currentSpec?.let { playRange(it.from, it.to, it.loop) }
        }
    }

    fun cycleSpeed() {
        val current = settingsCache.value.playbackSpeed
        val next = when {
            current < 0.9f -> 1.0f
            current < 1.1f -> 1.25f
            current < 1.4f -> 1.5f
            else -> 0.75f
        }
        viewModelScope.launch {
            settingsRepository.setPlaybackSpeed(next)
            player.setSpeed(next)
        }
    }

    fun toggleLoop() {
        val spec = currentSpec
        if (spec != null) {
            playRange(spec.from, spec.to, loop = !spec.loop)
            return
        }
        val selection = selectionFlow.value
        val start = selection.start
        if (start != null) {
            val end = selection.end ?: start
            playRange(start, end, loop = true)
        }
    }

    fun setFontSize(sp: Int) {
        viewModelScope.launch { settingsRepository.setFontSize(sp) }
    }

    fun selectReciter(reciter: Reciter) {
        viewModelScope.launch {
            settingsRepository.setReciter(reciter.id)
            currentSpec?.let { spec ->
                val surah = surahFlow.value ?: return@launch
                val settings = settingsCache.value
                val plan = PlaybackPlanBuilder.build(
                    surah = surah.index,
                    fromAyah = spec.from,
                    toAyah = spec.to,
                    repeatPerAyah = settings.repeatPerAyah,
                    loopRange = spec.loop,
                    ayahCountInSurah = surah.ayahCount,
                )
                player.play(plan, reciter, settings.playbackSpeed)
            }
        }
    }

    private fun playRange(from: Int, to: Int, loop: Boolean) {
        val surah = surahFlow.value ?: return
        val settings = settingsCache.value
        currentSpec = PlanSpec(from = from, to = to, loop = loop)
        val plan = PlaybackPlanBuilder.build(
            surah = surah.index,
            fromAyah = from,
            toAyah = to,
            repeatPerAyah = settings.repeatPerAyah,
            loopRange = loop,
            ayahCountInSurah = surah.ayahCount,
        )
        player.play(plan, ReciterCatalog.byId(settings.reciterId), settings.playbackSpeed)
    }

    override fun onCleared() {
        super.onCleared()
    }

    companion object {
        const val ARG_SURAH = "surah"
        const val ARG_AYAH = "ayah"
    }
}
