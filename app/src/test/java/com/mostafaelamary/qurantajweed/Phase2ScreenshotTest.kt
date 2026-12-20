package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.local.QuranMetadataParser
import com.mostafaelamary.qurantajweed.data.local.TanzilTextParser
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.data.repo.HifzStats
import com.mostafaelamary.qurantajweed.data.repo.ReviewItem
import com.mostafaelamary.qurantajweed.domain.model.RevelationType
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.ui.hifz.HifzContent
import com.mostafaelamary.qurantajweed.ui.hifz.sampleOverview
import com.mostafaelamary.qurantajweed.ui.review.ReviewContent
import com.mostafaelamary.qurantajweed.ui.review.ReviewUiState
import com.mostafaelamary.qurantajweed.ui.stats.StatisticsContent
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * لقطات شاشات المرحلة ٢ (الخطة، جلسة المراجعة، الإحصائيات) مرسومة على JVM
 * بنفس طريقة المرحلة ١، والنص القرآني فيها من ملف تنزيل المضمَّن.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
class Phase2ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val surahs: List<Surah> by lazy {
        val metadata = QuranMetadataParser.parse(
            File("src/main/assets/quran/quran-metadata.xml").readText(Charsets.UTF_8)
        )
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

    private fun verseText(surah: Int, ayah: Int): String =
        TanzilTextParser.parse(
            File("src/main/assets/quran/tanzil-uthmani.txt").readLines(Charsets.UTF_8).asSequence()
        ).first { it.surah == surah && it.ayah == ayah }.text

    @Test
    fun planSetupScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HifzContent(
                        overview = sampleOverview(due = 6, memorized = 84).copy(plan = null, todayAssignment = null),
                        surahs = surahs,
                        message = null,
                        notificationsAllowed = true,
                        onRequestNotificationPermission = {},
                        onOpenNotificationSettings = {},
                        onSavePlan = { _, _, _, _, _ -> },
                        onUpdateReminder = { _, _, _ -> },
                        onCompleteToday = {},
                        onStartReview = {},
                        onMessageShown = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/plan-setup.png")
    }

    @Test
    fun hifzOverviewScreen() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HifzContent(
                        overview = sampleOverview(due = 6, memorized = 84),
                        surahs = surahs,
                        message = null,
                        notificationsAllowed = true,
                        onRequestNotificationPermission = {},
                        onOpenNotificationSettings = {},
                        onSavePlan = { _, _, _, _, _ -> },
                        onUpdateReminder = { _, _, _ -> },
                        onCompleteToday = {},
                        onStartReview = {},
                        onMessageShown = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/hifz-overview.png")
    }

    @Test
    fun reviewSessionScreen() {
        val items = listOf(
            ReviewItem(1, 2, "البقرة", 255, verseText(2, 255), intervalDays = 6, repetitions = 2),
            ReviewItem(2, 2, "البقرة", 256, verseText(2, 256), intervalDays = 1, repetitions = 1),
            ReviewItem(3, 2, "البقرة", 257, verseText(2, 257), intervalDays = 0, repetitions = 0),
        )
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ReviewContent(
                        state = ReviewUiState(
                            items = items,
                            index = 0,
                            revealed = true,
                            loading = false,
                            finished = false,
                            reviewedCount = 0,
                        ),
                        onBack = {},
                        onReveal = {},
                        onGrade = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/review-session.png")
    }

    @Test
    fun statisticsScreen() {
        val today = 20_000L
        val stats = HifzStats(
            streakDays = 12,
            memorizedVerses = 84,
            masteryPercent = 37,
            dueToday = 6,
            reviewsToday = 9,
            activity = listOf(
                today - 6 to 4, today - 5 to 7, today - 4 to 0,
                today - 3 to 12, today - 2 to 5, today - 1 to 9, today to 9,
            ),
        )
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    StatisticsContent(stats = stats)
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/statistics.png")
    }
}
