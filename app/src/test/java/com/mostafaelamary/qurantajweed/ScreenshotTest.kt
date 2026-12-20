package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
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
import com.mostafaelamary.qurantajweed.domain.model.JuzInfo
import com.mostafaelamary.qurantajweed.domain.model.RevelationType
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.playback.PlayerState
import com.mostafaelamary.qurantajweed.ui.reader.ReaderContent
import com.mostafaelamary.qurantajweed.ui.reader.ReaderUiState
import com.mostafaelamary.qurantajweed.ui.surah.SurahListContent
import com.mostafaelamary.qurantajweed.ui.surah.SurahListUiState
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * لقطات شاشة حقيقية للواجهة تُرسم على JVM عبر Robolectric (رسوميات أصلية) وRoborazzi،
 * لأن تشغيل محاكي أندرويد غير متاح في بيئة البناء.
 * النص المستخدم في اللقطات مأخوذ من ملف تنزيل المضمَّن نفسه.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val asset: List<TanzilVerseRow> by lazy {
        val file = File("src/main/assets/quran/tanzil-uthmani.txt")
        TanzilTextParser.parse(file.readLines(Charsets.UTF_8).asSequence())
            .map { TanzilVerseRow(it.surah, it.ayah, it.text) }
    }

    private data class TanzilVerseRow(val surah: Int, val ayah: Int, val text: String)

    private val metadata by lazy {
        QuranMetadataParser.parse(File("src/main/assets/quran/quran-metadata.xml").readText(Charsets.UTF_8))
    }

    private val surahStarts by lazy { metadata.suras.associate { it.index to it.start } }
    private val juzStarts by lazy {
        metadata.juzs.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }
    }
    private val pageStarts by lazy {
        metadata.pages.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }
    }

    private fun verses(surah: Int, from: Int, to: Int): List<Ayah> =
        asset.filter { it.surah == surah && it.ayah in from..to }
            .map { verse ->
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

    private val juzs: List<JuzInfo> by lazy {
        val names = surahs.associate { it.index to it.name }
        metadata.juzs.map { juz ->
            JuzInfo(
                index = juz.index,
                startSurah = juz.surah,
                startAyah = juz.ayah,
                surahName = names[juz.surah] ?: "",
            )
        }
    }

    @Test
    fun surahListScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SurahListContent(
                        state = SurahListUiState(
                            surahs = surahs,
                            juzs = juzs,
                            selectedTab = 0,
                            loading = false,
                        ),
                        onOpenSurah = {},
                        onOpenSearch = {},
                        onOpenSettings = {},
                        onTabSelected = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/surah-list.png")
    }

    @Test
    fun surahListNightScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.DARK) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SurahListContent(
                        state = SurahListUiState(
                            surahs = surahs,
                            juzs = juzs,
                            selectedTab = 1,
                            loading = false,
                        ),
                        onOpenSurah = {},
                        onOpenSearch = {},
                        onOpenSettings = {},
                        onTabSelected = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/juz-list-night.png")
    }

    @Test
    fun readerScreen() {
        val ayahs = verses(2, 1, 5)
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ReaderContent(
                        state = ReaderUiState(
                            surah = surahs[1],
                            ayahs = ayahs,
                            loading = false,
                            fontSizeSp = 26,
                            repeatPerAyah = 2,
                            speed = 1f,
                            reciter = ReciterCatalog.DEFAULT,
                            player = PlayerState(
                                isPlaying = true,
                                surah = 2,
                                currentAyah = 2,
                                fromAyah = 1,
                                toAyah = 5,
                                index = 1,
                                planSize = 10,
                                speed = 1f,
                                reciterName = ReciterCatalog.DEFAULT.arabicName,
                                positionMs = 4_000,
                                durationMs = 9_000,
                            ),
                            selectionStart = 1,
                            selectionEnd = 5,
                            loopRange = true,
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
        composeRule.onRoot().captureRoboImage("build/screenshots/reader.png")
    }
}
