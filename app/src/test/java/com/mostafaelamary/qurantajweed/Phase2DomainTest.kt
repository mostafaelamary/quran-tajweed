package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.plan.DailyAssignment
import com.mostafaelamary.qurantajweed.domain.plan.DailyPlanBuilder
import com.mostafaelamary.qurantajweed.domain.plan.QuranCursor
import com.mostafaelamary.qurantajweed.domain.stats.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPlanBuilderTest {

    private val ayahCounts = mapOf(
        1 to 7,
        2 to 286,
        112 to 4,
        113 to 5,
        114 to 6,
    )

    @Test
    fun buildsTodaysPortionFromTheCursor() {
        val assignment = DailyPlanBuilder.assignmentFor(QuranCursor(2, 1), 5, ayahCounts)

        assertEquals(DailyAssignment(2, 1, 5), assignment)
        assertEquals(5, assignment?.verseCount)
    }

    @Test
    fun doesNotCrossIntoSurahBoundary() {
        val assignment = DailyPlanBuilder.assignmentFor(QuranCursor(1, 6), 5, ayahCounts)

        assertEquals(DailyAssignment(1, 6, 7), assignment)
        assertEquals(2, assignment?.verseCount)
    }

    @Test
    fun advancesWithinTheSurah() {
        val cursor = QuranCursor(2, 1)
        val assignment = DailyPlanBuilder.assignmentFor(cursor, 5, ayahCounts)!!
        assertEquals(QuranCursor(2, 6), DailyPlanBuilder.advance(cursor, assignment, ayahCounts))
    }

    @Test
    fun advancesToTheNextSurahAtItsEnd() {
        val cursor = QuranCursor(1, 6)
        val assignment = DailyPlanBuilder.assignmentFor(cursor, 5, ayahCounts)!!
        assertEquals(QuranCursor(2, 1), DailyPlanBuilder.advance(cursor, assignment, ayahCounts))
    }

    @Test
    fun handlesShortSuras() {
        val cursor = QuranCursor(112, 1)
        val assignment = DailyPlanBuilder.assignmentFor(cursor, 10, ayahCounts)!!

        assertEquals(DailyAssignment(112, 1, 4), assignment)
        assertEquals(QuranCursor(113, 1), DailyPlanBuilder.advance(cursor, assignment, ayahCounts))
    }

    @Test
    fun finishingTheMushafIsDetectable() {
        val cursor = QuranCursor(114, 6)
        val assignment = DailyPlanBuilder.assignmentFor(cursor, 3, ayahCounts)!!

        assertEquals(DailyAssignment(114, 6, 6), assignment)
        val next = DailyPlanBuilder.advance(cursor, assignment, ayahCounts)
        assertEquals(QuranCursor(115, 1), next)
        assertTrue(DailyPlanBuilder.isFinished(next))
    }

    @Test
    fun clampsVersesPerDayToSupportedRange() {
        val low = DailyPlanBuilder.assignmentFor(QuranCursor(2, 1), 0, ayahCounts)
        assertEquals(1, low?.verseCount)

        val high = DailyPlanBuilder.assignmentFor(QuranCursor(2, 1), 999, ayahCounts)
        assertEquals(DailyPlanBuilder.MAX_VERSES_PER_DAY, high?.verseCount)
    }

    @Test
    fun returnsNullForUnknownSurah() {
        assertNull(DailyPlanBuilder.assignmentFor(QuranCursor(99, 1), 3, ayahCounts))
    }
}

class StatsCalculatorTest {

    private val today = 20_000L

    @Test
    fun emptyHistoryHasNoStreak() {
        assertEquals(0, StatsCalculator.streakDays(emptyList(), today))
    }

    @Test
    fun countsConsecutiveDaysEndingToday() {
        val days = listOf(today, today - 1, today - 2, today - 5)
        assertEquals(3, StatsCalculator.streakDays(days, today))
    }

    @Test
    fun streakSurvivesUntilTodayIsOver() {
        val days = listOf(today - 1, today - 2)
        assertEquals(2, StatsCalculator.streakDays(days, today))
    }

    @Test
    fun gapBreaksTheStreak() {
        val days = listOf(today, today - 2, today - 3)
        assertEquals(1, StatsCalculator.streakDays(days, today))
    }

    @Test
    fun oldHistoryWithoutRecentDaysIsZero() {
        assertEquals(0, StatsCalculator.streakDays(listOf(today - 4, today - 5), today))
    }

    @Test
    fun masteryIsTheShareOfMatureCards() {
        assertEquals(0, StatsCalculator.masteryPercent(emptyList(), 21))
        assertEquals(0, StatsCalculator.masteryPercent(listOf(1, 6, 20), 21))
        assertEquals(50, StatsCalculator.masteryPercent(listOf(21, 5), 21))
        assertEquals(100, StatsCalculator.masteryPercent(listOf(30, 90), 21))
    }

    @Test
    fun weeklyActivityIsOrderedOldestFirst() {
        val activity = StatsCalculator.lastDaysActivity(
            reviewTimestamps = listOf(today, today, today - 2),
            today = today,
            days = 7,
        )

        assertEquals(7, activity.size)
        assertEquals(today - 6, activity.first().first)
        assertEquals(today, activity.last().first)
        assertEquals(0, activity.first().second)
        assertEquals(2, activity.last().second)
        assertEquals(1, activity[4].second)
    }
}
