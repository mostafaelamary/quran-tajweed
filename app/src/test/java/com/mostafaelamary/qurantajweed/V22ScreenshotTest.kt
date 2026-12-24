package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.data.remote.ListenCatalog
import com.mostafaelamary.qurantajweed.domain.model.RevelationType
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.domain.prayer.Prayer
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerTimesCalculator
import com.mostafaelamary.qurantajweed.ui.listen.ListenContent
import com.mostafaelamary.qurantajweed.ui.listen.ListenUiState
import com.mostafaelamary.qurantajweed.ui.prayer.PrayerContent
import com.mostafaelamary.qurantajweed.ui.prayer.PrayerUiState
import com.mostafaelamary.qurantajweed.ui.salawat.SalawatContent
import com.mostafaelamary.qurantajweed.ui.salawat.SalawatUiState
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** لقطات v2.2: الاستماع، مواقيت الصلاة، والصلاة على النبي ﷺ. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
class V22ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val surahs = listOf(
        Surah(1, "الفاتحة", "Al-Fatihah", 7, RevelationType.MECCAN, 5),
        Surah(2, "البقرة", "Al-Baqarah", 286, RevelationType.MEDINAN, 87),
        Surah(3, "آل عمران", "Ali 'Imran", 200, RevelationType.MEDINAN, 89),
        Surah(18, "الكهف", "Al-Kahf", 110, RevelationType.MECCAN, 69),
        Surah(36, "يس", "Ya-Sin", 83, RevelationType.MECCAN, 41),
        Surah(55, "الرحمن", "Ar-Rahman", 78, RevelationType.MEDINAN, 97),
        Surah(67, "الملك", "Al-Mulk", 30, RevelationType.MECCAN, 77),
        Surah(112, "الإخلاص", "Al-Ikhlas", 4, RevelationType.MECCAN, 22),
    )

    @Test
    fun listenScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ListenContent(
                        state = ListenUiState(
                            reciters = ListenCatalog.ALL,
                            selected = ListenCatalog.ALL.first { it.id == "tablawi" },
                            surahs = surahs,
                            playingSurah = 36,
                            playingName = "سورة يس",
                            isPlaying = true,
                        ),
                        onSelectReciter = {},
                        onPlay = {},
                        onTogglePlayPause = {},
                        onStop = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/listen.png")
    }

    @Test
    fun prayerScreen() {
        val schedule = PrayerTimesCalculator.forDate(LocalDate.of(2026, 12, 24))
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PrayerContent(
                        state = PrayerUiState(
                            schedule = schedule,
                            next = schedule.of(Prayer.ASR),
                            remindersEnabled = true,
                            exactAlarmsAllowed = true,
                        ),
                        onToggleReminders = {},
                        onOpenAlarmSettings = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/prayer-times.png")
    }

    @Test
    fun salawatScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SalawatContent(
                        state = SalawatUiState(count = 1240, todayCount = 33),
                        onCount = {},
                        onReset = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/salawat.png")
    }
}
