package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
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

    private fun verses(surah: Int, from: Int, to: Int): List<Ayah> =
        asset.filter { it.surah == surah && it.ayah in from..to }
            .map { Ayah(it.surah, it.ayah, it.text, juz = 1, page = 1, globalIndex = 0) }

    private val surahs = listOf(
        Surah(1, "الفاتحة", "Al-Faatiha", 7, RevelationType.MECCAN, 5),
        Surah(2, "البقرة", "Al-Baqara", 286, RevelationType.MEDINAN, 87),
        Surah(3, "آل عمران", "Aal-i-Imraan", 200, RevelationType.MEDINAN, 89),
        Surah(4, "النساء", "An-Nisaa", 176, RevelationType.MEDINAN, 92),
        Surah(5, "المائدة", "Al-Maaida", 120, RevelationType.MEDINAN, 112),
        Surah(6, "الأنعام", "Al-An'aam", 165, RevelationType.MECCAN, 55),
        Surah(7, "الأعراف", "Al-A'raaf", 206, RevelationType.MECCAN, 39),
        Surah(8, "الأنفال", "Al-Anfaal", 75, RevelationType.MEDINAN, 88),
        Surah(9, "التوبة", "At-Tawba", 129, RevelationType.MEDINAN, 113),
        Surah(10, "يونس", "Yunus", 109, RevelationType.MECCAN, 51),
    )

    private val juzs = listOf(
        JuzInfo(1, 1, 1, "الفاتحة"),
        JuzInfo(2, 2, 142, "البقرة"),
        JuzInfo(3, 2, 253, "البقرة"),
    )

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
