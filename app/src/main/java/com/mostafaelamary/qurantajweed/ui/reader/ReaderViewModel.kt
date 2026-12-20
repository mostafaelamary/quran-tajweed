package com.mostafaelamary.qurantajweed.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.local.QuranSeeder
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.data.repo.TafsirRepository
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.core.ArabicDigits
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
    val selfTest: Boolean = false,
    val revealedWords: Map<Int, Set<Int>> = emptyMap(),
    val alternateWords: Boolean = false,
    val marks: Map<Int, SelfTestMark> = emptyMap(),
    val selfTestMessage: String? = null,
    val tafsir: TafsirUiState? = null,
) {
    val currentAyah: Int get() = player.currentAyah
}

private data class Selection(val start: Int? = null, val end: Int? = null)

/** حالة وضع التسميع: مفتوح؟ أي آيات كُشفت؟ وما حكم المستخدم على كل آية؟ */
private data class SelfTestState(
    val enabled: Boolean = false,
    val revealedWords: Map<Int, Set<Int>> = emptyMap(),
    val marks: Map<Int, SelfTestMark> = emptyMap(),
    val message: String? = null,
)

/** تفسير آية معروض في الورقة السفلية. */
data class TafsirUiState(
    val surah: Int,
    val ayah: Int,
    val text: String? = null,
    val loading: Boolean = true,
)

private data class Meta(
    val surah: Surah?,
    val selection: Selection,
)

private data class PlanSpec(val from: Int, val to: Int, val loop: Boolean)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val repository: QuranRepository,
    private val settingsRepository: SettingsRepository,
    private val player: QuranPlayer,
    private val seeder: QuranSeeder,
    private val hifzRepository: HifzRepository,
    private val tafsirRepository: TafsirRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val surahIndex: Int = savedStateHandle.get<Int>(ARG_SURAH) ?: 1
    private val initialAyah: Int = savedStateHandle.get<Int>(ARG_AYAH) ?: 0

    private val surahFlow = MutableStateFlow<Surah?>(null)
    private val selectionFlow = MutableStateFlow(Selection())
    private val selfTestFlow = MutableStateFlow(SelfTestState())
    private val tafsirFlow = MutableStateFlow<TafsirUiState?>(null)
    private val settingsCache = MutableStateFlow(UserSettings())

    private var currentSpec: PlanSpec? = null

    private val meta = combine(surahFlow, selectionFlow) { surah, selection ->
        Meta(surah = surah, selection = selection)
    }

    private val extras = combine(
        meta,
        selfTestFlow,
        tafsirFlow,
    ) { metaState, selfTest, tafsir ->
        Triple(metaState, selfTest, tafsir)
    }

    val state: StateFlow<ReaderUiState> = combine(
        repository.ayahsOfSurah(surahIndex),
        settingsRepository.settings,
        player.state,
        extras,
    ) { ayahs, settings, playerState, extra ->
        val metaState = extra.first
        val selfTest = extra.second
        ReaderUiState(
            surah = metaState.surah,
            ayahs = ayahs,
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
            selfTest = selfTest.enabled,
            revealedWords = selfTest.revealedWords,
            alternateWords = settings.selfTestAlternateWords,
            marks = selfTest.marks,
            selfTestMessage = selfTest.message,
            tafsir = extra.third,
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

    /** تشغيل/إيقاف وضع التسميع: يخفي النص ويطلب من المستخدم الحكم على نفسه. */
    fun toggleSelfTest() {
        val current = selfTestFlow.value
        selfTestFlow.value = if (current.enabled) {
            SelfTestState(enabled = false)
        } else {
            SelfTestState(
                enabled = true,
                message = "وضع التسميع: اضغط الآية لتكشفها، ثم احكم على تلاوتك.",
            )
        }
    }

    /** كشف كلمة واحدة بالنقر عليها. */
    fun revealWord(ayah: Int, wordIndex: Int) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        val words = current.revealedWords[ayah].orEmpty()
        if (wordIndex in words) return
        selfTestFlow.value = current.copy(
            revealedWords = current.revealedWords + (ayah to (words + wordIndex)),
            message = null,
        )
    }

    /** كشف الآية كاملة بضغطة واحدة. */
    fun revealWholeAyah(ayah: Int, wordCount: Int) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        val words = current.revealedWords[ayah].orEmpty()
        selfTestFlow.value = current.copy(
            revealedWords = current.revealedWords + (ayah to (words + (0 until wordCount))),
            message = null,
        )
    }

    /** إعادة حجب الآية بعد كشفها. */
    fun hideAyah(ayah: Int) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        selfTestFlow.value = current.copy(revealedWords = current.revealedWords - ayah)
    }

    /** إخفاء كل الكلمات أو كلمة من كل كلمتين. */
    fun toggleSelfTestCoverage() {
        viewModelScope.launch {
            settingsRepository.setSelfTestAlternateWords(!settingsCache.value.selfTestAlternateWords)
        }
    }

    /** تسجيل حكم التسميع، وهو الذي يحرّك جدول المراجعة. */
    fun markAyah(ayah: Int, mark: SelfTestMark) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        viewModelScope.launch {
            val card = hifzRepository.markSelfTest(surahIndex, ayah, mark)
            val message = if (mark == SelfTestMark.CORRECT) {
                "أُثبتت الآية ${ArabicDigits.toArabic(ayah)}: صحيح. المراجعة القادمة بعد " +
                    "${ArabicDigits.toArabic(card.intervalDays)} يوم."
            } else {
                "الآية ${ArabicDigits.toArabic(ayah)}: خطأ. ستعود في المراجعة غداً."
            }
            selfTestFlow.value = selfTestFlow.value.copy(
                marks = selfTestFlow.value.marks + (ayah to mark),
                message = message,
            )
        }
    }

    fun openTafsir(ayah: Int) {
        tafsirFlow.value = TafsirUiState(surah = surahIndex, ayah = ayah, loading = true)
        viewModelScope.launch {
            val entry = tafsirRepository.tafsir(surahIndex, ayah)
            if (tafsirFlow.value?.ayah == ayah) {
                tafsirFlow.value = TafsirUiState(
                    surah = surahIndex,
                    ayah = ayah,
                    text = entry?.text,
                    loading = false,
                )
            }
        }
    }

    fun closeTafsir() {
        tafsirFlow.value = null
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
