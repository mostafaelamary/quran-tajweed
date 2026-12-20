package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.ui.home.HomeContent
import com.mostafaelamary.qurantajweed.ui.home.HomeUiState
import com.mostafaelamary.qurantajweed.ui.home.LastPositionUi
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** لقطة الشاشة الرئيسية الجديدة ببطاقاتها الأربع. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
class HomeScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun ayahText(surah: Int, ayah: Int): String =
        File("src/main/assets/quran/tanzil-uthmani.txt").readLines(Charsets.UTF_8)
            .first { line -> line.startsWith("$surah|$ayah|") }
            .split('|')[2]

    @Test
    fun homeScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeContent(
                        state = HomeUiState(
                            hijriDate = "١١ رجب ١٤٤٨ هـ",
                            lastPosition = LastPositionUi(
                                surah = 2,
                                surahName = "البقرة",
                                ayah = 18,
                                ayahCount = 286,
                                text = ayahText(2, 18),
                                wordIndex = 2,
                            ),
                            streakDays = 13,
                            goalVerses = 12,
                            versesToday = 4,
                            dueCount = 6,
                            memorizedVerses = 84,
                            loading = false,
                        ),
                        onContinueReading = {},
                        onSelfTest = {},
                        onListen = {},
                        onReview = {},
                        onAchievements = {},
                        onOpenSettings = {},
                        onOpenMushaf = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/home.png")
    }
}
