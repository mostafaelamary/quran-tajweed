package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.session.SessionBuilder
import com.mostafaelamary.qurantajweed.domain.session.SessionItemKind
import com.mostafaelamary.qurantajweed.domain.session.SessionVerse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** منطق بناء الجلسة المحدودة الوقت: الأولوية، الميزانية، والتقديرات. */
class SessionBuilderTest {

    private fun verses(count: Int, surah: Int = 2, startAyah: Int = 1): List<SessionVerse> =
        (0 until count).map { SessionVerse(surah, startAyah + it) }

    @Test
    fun fiveMinutesFitsTwelveOverdueReviews() {
        val plan = SessionBuilder.build(5, SessionBuilder.Candidates(overdue = verses(20)))

        assertEquals(12, plan.items.size)
        assertEquals(12, plan.overdueCount)
        assertEquals(300, plan.estimatedSeconds)
        assertEquals(0, plan.remainingSeconds)
    }

    @Test
    fun neverExceedsTheBudgetForAnySupportedDuration() {
        SessionBuilder.SUPPORTED_MINUTES.forEach { minutes ->
            val plan = SessionBuilder.build(
                minutes,
                SessionBuilder.Candidates(
                    overdue = verses(40, surah = 2),
                    newVerses = verses(10, surah = 67),
                    extra = verses(40, surah = 3),
                ),
            )
            assertTrue(
                "جلسة $minutes دقيقة تجاوزت ميزانيتها",
                plan.estimatedSeconds <= plan.budgetSeconds,
            )
        }
    }

    @Test
    fun overdueReviewsComeBeforeNewMemorizationThenExtraReview() {
        val plan = SessionBuilder.build(
            minutes = 10,
            candidates = SessionBuilder.Candidates(
                overdue = verses(3, surah = 2),
                newVerses = verses(2, surah = 67),
                extra = verses(1, surah = 3),
            ),
        )

        assertEquals(
            listOf(
                SessionItemKind.OVERDUE_REVIEW,
                SessionItemKind.OVERDUE_REVIEW,
                SessionItemKind.OVERDUE_REVIEW,
                SessionItemKind.NEW_MEMORIZATION,
                SessionItemKind.NEW_MEMORIZATION,
                SessionItemKind.EXTRA_REVIEW,
            ),
            plan.items.map { it.kind },
        )
        // ٣ مراجعات × ٢٥ ثانية + حفظان × ٦٠ ثانية + مراجعة إضافية × ٢٠ ثانية
        assertEquals(3 * 25 + 2 * 60 + 20, plan.estimatedSeconds)
    }

    @Test
    fun fullOverdueBacklogLeavesNoRoomForNewMemorization() {
        val plan = SessionBuilder.build(
            minutes = 5,
            candidates = SessionBuilder.Candidates(
                overdue = verses(20),
                newVerses = verses(3, surah = 67),
            ),
        )

        assertEquals(12, plan.overdueCount)
        assertEquals(0, plan.newCount)
        assertEquals(0, plan.extraCount)
    }

    @Test
    fun extraReviewsFillWhateverTimeIsLeft() {
        val plan = SessionBuilder.build(
            minutes = 5,
            candidates = SessionBuilder.Candidates(
                overdue = verses(2),
                newVerses = verses(1, surah = 67),
                extra = verses(20, surah = 3),
            ),
        )

        assertEquals(2, plan.overdueCount)
        assertEquals(1, plan.newCount)
        assertEquals(9, plan.extraCount)
        assertEquals(290, plan.estimatedSeconds)
        assertEquals(10, plan.remainingSeconds)
    }

    @Test
    fun noCandidatesMeansAnEmptyPlan() {
        val plan = SessionBuilder.build(10, SessionBuilder.Candidates())

        assertTrue(plan.isEmpty)
        assertEquals(0, plan.estimatedSeconds)
        assertEquals(600, plan.remainingSeconds)
    }

    @Test
    fun durationIsClampedToTheAllowedRange() {
        assertEquals(60, SessionBuilder.build(0, SessionBuilder.Candidates()).budgetSeconds)
        assertEquals(60, SessionBuilder.build(-30, SessionBuilder.Candidates()).budgetSeconds)
        assertEquals(240 * 60, SessionBuilder.build(10_000, SessionBuilder.Candidates()).budgetSeconds)
    }

    @Test
    fun shortSessionStopsAtTheAvailableVerses() {
        val plan = SessionBuilder.build(
            minutes = 30,
            candidates = SessionBuilder.Candidates(overdue = verses(2)),
        )

        assertEquals(2, plan.items.size)
        assertEquals(50, plan.estimatedSeconds)
        assertEquals(30 * 60 - 50, plan.remainingSeconds)
    }

    @Test
    fun everyItemCarriesTheEstimateOfItsKind() {
        val plan = SessionBuilder.build(
            minutes = 10,
            candidates = SessionBuilder.Candidates(
                overdue = verses(1),
                newVerses = verses(1, surah = 67),
                extra = verses(1, surah = 3),
            ),
        )

        plan.items.forEach { item ->
            assertEquals(SessionBuilder.estimateSeconds(item.kind), item.estimatedSeconds)
        }
        assertEquals(
            SessionBuilder.SECONDS_PER_OVERDUE_REVIEW + SessionBuilder.SECONDS_PER_NEW_VERSE +
                SessionBuilder.SECONDS_PER_EXTRA_REVIEW,
            plan.estimatedSeconds,
        )
    }

    @Test
    fun reviewCountCountsDueAndExtraTogether() {
        val plan = SessionBuilder.build(
            minutes = 10,
            candidates = SessionBuilder.Candidates(overdue = verses(4), extra = verses(2, surah = 3)),
        )

        assertEquals(4, plan.overdueCount)
        assertEquals(2, plan.extraCount)
        assertEquals(6, plan.reviewCount)
    }

    @Test
    fun theAppOffersTheFourDurationsTheUserAskedFor() {
        assertEquals(listOf(5, 10, 15, 30), SessionBuilder.SUPPORTED_MINUTES)
    }
}
