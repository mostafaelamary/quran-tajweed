package com.mostafaelamary.qurantajweed

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.local.QuranIndexer
import com.mostafaelamary.qurantajweed.data.local.QuranMetadataParser
import com.mostafaelamary.qurantajweed.data.local.TanzilTextParser
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.domain.model.RevelationType
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.playback.PlayerState
import com.mostafaelamary.qurantajweed.ui.reader.ReaderContent
import com.mostafaelamary.qurantajweed.ui.reader.ReaderUiState
import com.mostafaelamary.qurantajweed.ui.reader.TafsirSheet
import com.mostafaelamary.qurantajweed.ui.reader.TafsirUiState
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * لقطات شاشات المرحلة ٣: وضع التسميع في القارئ، وورقة التفسير.
 * النصان (القرآن والتفسير) من الملفين المضمَّنين نفسهما.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
class SelfTestScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val metadata by lazy {
        QuranMetadataParser.parse(File("src/main/assets/quran/quran-metadata.xml").readText(Charsets.UTF_8))
    }

    private val verses by lazy {
        TanzilTextParser.parse(
            File("src/main/assets/quran/tanzil-uthmani.txt").readLines(Charsets.UTF_8).asSequence()
        ).toList()
    }

    private val surahStarts by lazy { metadata.suras.associate { it.index to it.start } }
    private val juzStarts by lazy {
        metadata.juzs.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }
    }
    private val pageStarts by lazy {
        metadata.pages.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }
    }

    private val surahs: List<Surah> by lazy {
        metadata.suras.map { sura ->
            Surah(
                index = sura.index,
                name = sura.name,
                englishName = sura.englishName,
                ayahCount = sura.ayahCount,
                revelationType = if (sura.revelationType.equals("Medinan", ignoreCase = true)) {
                    RevelationType.MEDINAN
                } else {
                    RevelationType.MECCAN
                },
                revelationOrder = sura.revelationOrder,
            )
        }
    }

    private fun ayahs(surah: Int, from: Int, to: Int): List<Ayah> =
        verses.filter { it.surah == surah && it.ayah in from..to }.map { verse ->
            val global = QuranIndexer.globalIndex(verse.surah, verse.ayah, surahStarts)
            Ayah(
                surah = verse.surah,
                ayah = verse.ayah,
                text = verse.text,
                juz = QuranIndexer.boundaryFor(global, juzStarts),
                page = QuranIndexer.boundaryFor(global, pageStarts),
                globalIndex = global,
            )
        }

    private fun tafsirText(surah: Int, ayah: Int): String =
        File("src/main/assets/tafsir/jalalayn.txt").readLines(Charsets.UTF_8)
            .first { it.startsWith("$surah:$ayah\t") }
            .substringAfter('\t')

    @Test
    fun readerSelfTestScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ReaderContent(
                        state = ReaderUiState(
                            surah = surahs[66],
                            ayahs = ayahs(67, 1, 6),
                            loading = false,
                            fontSizeSp = 26,
                            repeatPerAyah = 1,
                            speed = 1f,
                            reciter = ReciterCatalog.DEFAULT,
                            player = PlayerState(),
                            selfTest = true,
                            revealedWords = mapOf(1 to setOf(0), 2 to setOf(0, 1, 2, 3)),
                            alternateWords = false,
                            marks = mapOf(1 to SelfTestMark.CORRECT),
                            selfTestMessage = "أُثبتت الآية ١: صحيح. المراجعة القادمة بعد ٦ يوم.",
                        ),
                        onBack = {},
                        onAyahTap = {},
                        onAyahLongPress = {},
                        onTogglePlay = {},
                        onPrevious = {},
                        onNext = {},
                        onCycleSpeed = {},
                        onCycleRepeat = {},
                        onToggleLoop = {},
                        onIncreaseFont = {},
                        onDecreaseFont = {},
                        onOpenReciters = {},
                        onClearSelection = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/reader-selftest.png")
    }

    @Test
    fun tafsirSheetScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        TafsirSheet(
                            state = TafsirUiState(
                                surah = 2,
                                ayah = 255,
                                text = tafsirText(2, 255),
                                loading = false,
                            )
                        )
                    }
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/tafsir-sheet.png")
    }
}
