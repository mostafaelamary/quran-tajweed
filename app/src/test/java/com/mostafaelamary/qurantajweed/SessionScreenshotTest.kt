package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.data.repo.SessionItemView
import com.mostafaelamary.qurantajweed.domain.session.SessionBuilder
import com.mostafaelamary.qurantajweed.domain.session.SessionItemKind
import com.mostafaelamary.qurantajweed.ui.session.SessionContent
import com.mostafaelamary.qurantajweed.ui.session.SessionPhase
import com.mostafaelamary.qurantajweed.ui.session.SessionUiState
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * لقطات جلسة «عندي ١٠ دقايق»: شاشة البناء، عنصر مراجعة، عنصر حفظ جديد، وشاشة النهاية.
 * النص القرآني فيها من ملف تنزيل المضمَّن نفسه، مرسومة على JVM كما في بقية اللقطات.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h891dp-xxhdpi")
class SessionScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun ayahText(surah: Int, ayah: Int): String =
        File("src/main/assets/quran/tanzil-uthmani.txt").readLines(Charsets.UTF_8)
            .first { line -> line.startsWith("$surah|$ayah|") }
            .split('|')[2]

    private fun reviewItem(surah: Int, ayah: Int, surahName: String, repetitions: Int = 2) = SessionItemView(
        kind = SessionItemKind.OVERDUE_REVIEW,
        surah = surah,
        surahName = surahName,
        ayah = ayah,
        text = ayahText(surah, ayah),
        estimatedSeconds = SessionBuilder.SECONDS_PER_OVERDUE_REVIEW,
        repetitions = repetitions,
        intervalDays = 6,
    )

    private val planItems = listOf(
        reviewItem(2, 255, "البقرة"),
        reviewItem(2, 256, "البقرة"),
        reviewItem(2, 257, "البقرة", repetitions = 1),
        SessionItemView(
            kind = SessionItemKind.NEW_MEMORIZATION,
            surah = 67,
            surahName = "الملك",
            ayah = 1,
            text = ayahText(67, 1),
            estimatedSeconds = SessionBuilder.SECONDS_PER_NEW_VERSE,
        ),
        SessionItemView(
            kind = SessionItemKind.NEW_MEMORIZATION,
            surah = 67,
            surahName = "الملك",
            ayah = 2,
            text = ayahText(67, 2),
            estimatedSeconds = SessionBuilder.SECONDS_PER_NEW_VERSE,
        ),
        SessionItemView(
            kind = SessionItemKind.EXTRA_REVIEW,
            surah = 3,
            surahName = "آل عمران",
            ayah = 8,
            text = ayahText(3, 8),
            estimatedSeconds = SessionBuilder.SECONDS_PER_EXTRA_REVIEW,
            repetitions = 3,
            intervalDays = 15,
        ),
    )

    private fun content(state: SessionUiState) {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SessionContent(
                        state = state,
                        onBack = {},
                        onPickMinutes = {},
                        onBegin = {},
                        onReveal = {},
                        onGrade = {},
                        onMemorize = {},
                        onFinishEarly = {},
                    )
                }
            }
        }
    }

    @Test
    fun sessionReadyScreen() {
        content(
            SessionUiState(
                phase = SessionPhase.READY,
                minutes = 10,
                items = planItems,
                budgetSeconds = 600,
                plannedSeconds = planItems.sumOf { it.estimatedSeconds },
            ),
        )
        composeRule.onRoot().captureRoboImage("build/screenshots/session-ready.png")
    }

    @Test
    fun sessionReviewScreen() {
        content(
            SessionUiState(
                phase = SessionPhase.RUNNING,
                minutes = 10,
                items = planItems,
                index = 0,
                revealed = true,
                budgetSeconds = 600,
                plannedSeconds = planItems.sumOf { it.estimatedSeconds },
            ),
        )
        composeRule.onRoot().captureRoboImage("build/screenshots/session-review.png")
    }

    @Test
    fun sessionMemorizeScreen() {
        content(
            SessionUiState(
                phase = SessionPhase.RUNNING,
                minutes = 10,
                items = planItems,
                index = 3,
                revealed = false,
                budgetSeconds = 600,
                plannedSeconds = planItems.sumOf { it.estimatedSeconds },
                reviewedCount = 3,
            ),
        )
        composeRule.onRoot().captureRoboImage("build/screenshots/session-memorize.png")
    }

    @Test
    fun sessionDoneScreen() {
        content(
            SessionUiState(
                phase = SessionPhase.FINISHED,
                minutes = 10,
                items = planItems,
                index = planItems.size,
                budgetSeconds = 600,
                plannedSeconds = planItems.sumOf { it.estimatedSeconds },
                reviewedCount = 3,
                memorizedCount = 2,
                extraReviewedCount = 1,
            ),
        )
        composeRule.onRoot().captureRoboImage("build/screenshots/session-done.png")
    }
}
