package com.mostafaelamary.qurantajweed.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.data.repo.TafsirRepository
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.domain.playback.PlaybackPlanBuilder
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.playback.PlayerState
import com.mostafaelamary.qurantajweed.playback.QuranPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** تفسير آية معروض في الورقة السفلية. */
data class TafsirUiState(
    val surah: Int,
    val ayah: Int,
    val text: String? = null,
    val loading: Boolean = true,
)

/** حالة صفحة المصحف المعروضة. */
data class ReaderUiState(
    val pageNumber: Int = 1,
    val pageCount: Int = 604,
    val juz: Int = 1,
    val ayahs: List<Ayah> = emptyList(),
    val surahNames: Map<Int, String> = emptyMap(),
    val loading: Boolean = true,
    val fontSizeSp: Int = UserSettings.DEFAULT_FONT_SIZE,
    val repeatPerAyah: Int = 1,
    val speed: Float = 1f,
    val reciter: Reciter = ReciterCatalog.DEFAULT,
    val player: PlayerState = PlayerState(),
    val loopRange: Boolean = false,
    val selfTest: Boolean = false,
    val revealedWords: Map<String, Set<Int>> = emptyMap(),
    val marks: Map<String, SelfTestMark> = emptyMap(),
    val alternateWords: Boolean = false,
    val selfTestMessage: String? = null,
    val tafsir: TafsirUiState? = null,
) {
    val currentAyah: Int get() = player.currentAyah

    /** عنوان الصفحة: أسماء السور التي تبدأ فيها الصفحة أو تحتويها. */
    val pageTitle: String
        get() {
            val names = ayahs.mapNotNull { surahNames[it.surah] }.distinct()
            return when {
                names.isEmpty() -> "المصحف"
                names.size == 1 -> "سورة ${names.first()}"
                else -> names.joinToString(" · ") { "سورة $it" }
            }
        }

    /** السور التي تبدأ داخل هذه الصفحة (لعرض بطاقة عنوان السورة). */
    val surahStarts: List<Int>
        get() = ayahs.filter { it.ayah == 1 }.map { it.surah }.distinct()

    val markedCount: Int get() = marks.size
    val correctCount: Int get() = marks.values.count { it == SelfTestMark.CORRECT }
    val wrongCount: Int get() = marks.values.count { it == SelfTestMark.WRONG }
}

private data class SelfTestState(
    val enabled: Boolean = false,
    val revealedWords: Map<String, Set<Int>> = emptyMap(),
    val marks: Map<String, SelfTestMark> = emptyMap(),
    val message: String? = null,
)

private fun keyOf(surah: Int, ayah: Int): String = "$surah:$ayah"

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val repository: QuranRepository,
    private val settingsRepository: SettingsRepository,
    private val player: QuranPlayer,
    private val hifzRepository: HifzRepository,
    private val tafsirRepository: TafsirRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val surahIndex: Int = savedStateHandle.get<Int>(ARG_SURAH) ?: 1
    private val initialAyah: Int = savedStateHandle.get<Int>(ARG_AYAH) ?: 0
    private val startInSelfTest: Boolean = savedStateHandle.get<Boolean>(ARG_TEST) ?: false

    private val pageFlow = MutableStateFlow(0)
    private val pageCountFlow = MutableStateFlow(604)
    private val surahsFlow = MutableStateFlow<List<Surah>>(emptyList())
    private val selfTestFlow = MutableStateFlow(
        if (startInSelfTest) {
            SelfTestState(
                enabled = true,
                message = "وضع التسميع: اضغط الكلمة المخفية لتكشفها، ثم احكم على تلاوتك.",
            )
        } else {
            SelfTestState()
        }
    )
    private val tafsirFlow = MutableStateFlow<TafsirUiState?>(null)
    private val settingsCache = MutableStateFlow(UserSettings())

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settingsCache.value = it }
        }
        viewModelScope.launch {
            surahsFlow.value = repository.surahsOnce()
            pageCountFlow.value = repository.pageCount().coerceAtLeast(1)
            val target = if (initialAyah > 0) {
                repository.ayah(surahIndex, initialAyah)
            } else {
                repository.ayah(surahIndex, 1)
            }
            pageFlow.value = target?.page ?: 1
            settingsRepository.setLastPosition(surahIndex, initialAyah.coerceAtLeast(1))
        }
        viewModelScope.launch {
            player.state.collect { state ->
                if (state.surah > 0 && state.currentAyah > 0) {
                    settingsRepository.setLastPosition(state.surah, state.currentAyah)
                }
            }
        }
    }

    private val ayahsFlow = pageFlow.flatMapLatest { page ->
        if (page <= 0) MutableStateFlow(emptyList()) else repository.ayahsOfPage(page)
    }

    val state: StateFlow<ReaderUiState> = combine(
        ayahsFlow,
        settingsRepository.settings,
        player.state,
        pageFlow,
        pageCountFlow,
        surahsFlow,
        selfTestFlow,
        tafsirFlow,
    ) { values ->
        val ayahs = values[0] as List<Ayah>
        val settings = values[1] as UserSettings
        val playerState = values[2] as PlayerState
        val page = values[3] as Int
        val pageCount = values[4] as Int
        val surahs = values[5] as List<Surah>
        val selfTest = values[6] as SelfTestState
        val tafsir = values[7] as TafsirUiState?
        ReaderUiState(
            pageNumber = if (page > 0) page else 1,
            pageCount = pageCount,
            juz = ayahs.firstOrNull()?.juz ?: 1,
            ayahs = ayahs,
            surahNames = surahs.associate { it.index to it.name },
            loading = ayahs.isEmpty(),
            fontSizeSp = settings.fontSizeSp,
            repeatPerAyah = settings.repeatPerAyah,
            speed = settings.playbackSpeed,
            reciter = ReciterCatalog.byId(settings.reciterId),
            player = playerState,
            loopRange = playerState.loopRange,
            selfTest = selfTest.enabled,
            revealedWords = selfTest.revealedWords,
            marks = selfTest.marks,
            alternateWords = settings.selfTestAlternateWords,
            selfTestMessage = selfTest.message,
            tafsir = tafsir,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReaderUiState(),
    )

    fun onPageChanged(page: Int) {
        if (page != pageFlow.value) {
            pageFlow.value = page
            val first = state.value.ayahs.firstOrNull()
            if (first != null) {
                viewModelScope.launch { settingsRepository.setLastPosition(first.surah, first.ayah) }
            }
        }
    }

    /** نقرة على آية في الصفحة: تشغيلها منفردة. */
    fun onAyahTap(surah: Int, ayah: Int) {
        playRange(surah, ayah, ayah, loop = false)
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
        viewModelScope.launch { settingsRepository.setRepeatPerAyah(next) }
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

    /** تكرار الآية/المقطع: يُعاد تشغيل النطاق الحالي بحلقة. */
    fun toggleLoop() {
        val playing = player.state.value
        if (playing.surah <= 0) return
        playRange(
            surah = playing.surah,
            from = playing.fromAyah.coerceAtLeast(playing.currentAyah.coerceAtLeast(1)),
            to = playing.toAyah.coerceAtLeast(playing.currentAyah.coerceAtLeast(1)),
            loop = !playing.loopRange,
        )
    }

    fun setFontSize(sp: Int) {
        viewModelScope.launch { settingsRepository.setFontSize(sp) }
    }

    fun selectReciter(reciter: Reciter) {
        viewModelScope.launch {
            settingsRepository.setReciter(reciter.id)
            val playing = player.state.value
            if (playing.surah > 0 && playing.currentAyah > 0) {
                playRange(playing.surah, playing.fromAyah.coerceAtLeast(1), playing.toAyah, playing.loopRange)
            }
        }
    }

    private fun playRange(surah: Int, from: Int, to: Int, loop: Boolean) {
        val settings = settingsCache.value
        val ayahCount = surahsFlow.value.firstOrNull { it.index == surah }?.ayahCount ?: (to.coerceAtLeast(from))
        val plan = PlaybackPlanBuilder.build(
            surah = surah,
            fromAyah = from,
            toAyah = to,
            repeatPerAyah = settings.repeatPerAyah,
            loopRange = loop,
            ayahCountInSurah = ayahCount,
        )
        player.play(plan, ReciterCatalog.byId(settings.reciterId), settings.playbackSpeed)
    }

    // ---------- وضع التسميع ----------

    fun toggleSelfTest() {
        val current = selfTestFlow.value
        selfTestFlow.value = if (current.enabled) {
            SelfTestState()
        } else {
            SelfTestState(
                enabled = true,
                message = "وضع التسميع: اضغط الكلمة المخفية لتكشفها، ثم احكم على تلاوتك.",
            )
        }
    }

    fun revealWord(surah: Int, ayah: Int, wordIndex: Int) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        val key = keyOf(surah, ayah)
        val words = current.revealedWords[key].orEmpty()
        if (wordIndex in words) return
        selfTestFlow.value = current.copy(
            revealedWords = current.revealedWords + (key to (words + wordIndex)),
            message = null,
        )
    }

    /** تلميح: يكشف كلمة واحدة فقط من الكلمات المخفية المتبقية. */
    fun hintWord(surah: Int, ayah: Int, wordCount: Int, alternateWords: Boolean) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        val key = keyOf(surah, ayah)
        val words = current.revealedWords[key].orEmpty()
        val next = (0 until wordCount).firstOrNull { index ->
            isHiddenIndex(alternateWords, index) && index !in words
        } ?: return
        selfTestFlow.value = current.copy(
            revealedWords = current.revealedWords + (key to (words + next)),
            message = "تلميح: كُشفت كلمة واحدة في الآية ${ArabicDigits.toArabic(ayah)}.",
        )
    }

    fun revealWholeAyah(surah: Int, ayah: Int, wordCount: Int) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        val key = keyOf(surah, ayah)
        val words = current.revealedWords[key].orEmpty()
        selfTestFlow.value = current.copy(
            revealedWords = current.revealedWords + (key to (words + (0 until wordCount))),
            message = null,
        )
    }

    fun hideAyah(surah: Int, ayah: Int) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        selfTestFlow.value = current.copy(revealedWords = current.revealedWords - keyOf(surah, ayah))
    }

    fun toggleSelfTestCoverage() {
        viewModelScope.launch {
            settingsRepository.setSelfTestAlternateWords(!settingsCache.value.selfTestAlternateWords)
        }
    }

    /** تسجيل حكم التسميع، وهو الذي يحرّك جدول المراجعة. */
    fun markAyah(surah: Int, ayah: Int, mark: SelfTestMark) {
        val current = selfTestFlow.value
        if (!current.enabled) return
        viewModelScope.launch {
            val card = hifzRepository.markSelfTest(surah, ayah, mark)
            val message = if (mark == SelfTestMark.CORRECT) {
                "الآية ${ArabicDigits.toArabic(ayah)}: صحيح ✓ — المراجعة بعد " +
                    "${ArabicDigits.toArabic(card.intervalDays)} يوم."
            } else {
                "الآية ${ArabicDigits.toArabic(ayah)}: خطأ ✗ — ستعود غداً."
            }
            selfTestFlow.value = selfTestFlow.value.copy(
                marks = selfTestFlow.value.marks + (keyOf(surah, ayah) to mark),
                message = message,
            )
        }
    }

    /** إنهاء جلسة التسميع مع ملخص قصير. */
    fun finishSelfTest() {
        val current = selfTestFlow.value
        val correct = current.marks.values.count { it == SelfTestMark.CORRECT }
        val wrong = current.marks.values.count { it == SelfTestMark.WRONG }
        val summary = if (current.marks.isEmpty()) {
            "أنهيت الجلسة دون تسجيل أي آية."
        } else {
            "أنهيت الجلسة: ${ArabicDigits.toArabic(correct)} صحيح و${ArabicDigits.toArabic(wrong)} خطأ، " +
                "وكلها محسوبة في جدول المراجعة."
        }
        selfTestFlow.value = SelfTestState(enabled = false, message = summary)
    }

    // ---------- التفسير ----------

    fun openTafsir(surah: Int, ayah: Int) {
        tafsirFlow.value = TafsirUiState(surah = surah, ayah = ayah, loading = true)
        viewModelScope.launch {
            val entry = tafsirRepository.tafsir(surah, ayah)
            if (tafsirFlow.value?.surah == surah && tafsirFlow.value?.ayah == ayah) {
                tafsirFlow.value = TafsirUiState(
                    surah = surah,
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

    companion object {
        const val ARG_SURAH = "surah"
        const val ARG_AYAH = "ayah"
        const val ARG_TEST = "test"

        /** هل الكلمة مخفية في وضع التسميع؟ كل الكلمات، أو كلمة من كل كلمتين. */
        fun isHiddenIndex(alternateWords: Boolean, index: Int): Boolean =
            !alternateWords || index % 2 == 0
    }
}
