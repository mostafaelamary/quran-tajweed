package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import com.mostafaelamary.qurantajweed.domain.srs.Sm2Scheduler
import com.mostafaelamary.qurantajweed.domain.srs.SrsCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Sm2SchedulerTest {

    private val today = 20_000L

    @Test
    fun gradeMappingMatchesTheSm2QualityScale() {
        assertEquals(0, ReviewGrade.AGAIN.quality)
        assertEquals(3, ReviewGrade.HARD.quality)
        assertEquals(4, ReviewGrade.GOOD.quality)
        assertEquals(5, ReviewGrade.EASY.quality)
    }

    @Test
    fun firstSuccessfulReviewSchedulesOneDayAhead() {
        val card = Sm2Scheduler.newCard(today)
        val after = Sm2Scheduler.review(card, ReviewGrade.GOOD, today)

        assertEquals(1, after.repetitions)
        assertEquals(1, after.intervalDays)
        assertEquals(today + 1, after.dueEpochDay)
        assertEquals(2.5, after.easeFactor, 0.0001)
    }

    @Test
    fun secondSuccessfulReviewSchedulesSixDaysAhead() {
        val first = Sm2Scheduler.review(Sm2Scheduler.newCard(today), ReviewGrade.GOOD, today)
        val second = Sm2Scheduler.review(first, ReviewGrade.GOOD, today + 1)

        assertEquals(2, second.repetitions)
        assertEquals(6, second.intervalDays)
        assertEquals(today + 1 + 6, second.dueEpochDay)
    }

    @Test
    fun thirdReviewMultipliesByEaseFactor() {
        var card = Sm2Scheduler.newCard(today)
        card = Sm2Scheduler.review(card, ReviewGrade.GOOD, today)
        card = Sm2Scheduler.review(card, ReviewGrade.GOOD, today)
        val third = Sm2Scheduler.review(card, ReviewGrade.GOOD, today)

        // 6 أيام × معامل السهولة 2.5 = 15
        assertEquals(3, third.repetitions)
        assertEquals(15, third.intervalDays)
    }

    @Test
    fun easyRaisesEaseFactorAndHardLowersIt() {
        val base = Sm2Scheduler.newCard(today)

        val easy = Sm2Scheduler.review(base, ReviewGrade.EASY, today)
        assertEquals(2.6, easy.easeFactor, 0.0001)

        val hard = Sm2Scheduler.review(base, ReviewGrade.HARD, today)
        assertEquals(2.36, hard.easeFactor, 0.0001)
    }

    @Test
    fun againCountsALapseAndRestartsTheInterval() {
        var card = Sm2Scheduler.newCard(today)
        card = Sm2Scheduler.review(card, ReviewGrade.GOOD, today)
        card = Sm2Scheduler.review(card, ReviewGrade.GOOD, today)

        val lapsed = Sm2Scheduler.review(card, ReviewGrade.AGAIN, today)

        assertEquals(0, lapsed.repetitions)
        assertEquals(1, lapsed.intervalDays)
        assertEquals(1, lapsed.lapses)
        assertEquals(today + 1, lapsed.dueEpochDay)
        // SM-2 يخفض معامل السهولة بمقدار 0.8 عند تقييم 0
        assertEquals(1.7, lapsed.easeFactor, 0.0001)
    }

    @Test
    fun easeFactorNeverDropsBelowTheFloor() {
        var card = Sm2Scheduler.newCard(today)
        repeat(6) { card = Sm2Scheduler.review(card, ReviewGrade.AGAIN, today) }

        assertEquals(Sm2Scheduler.MIN_EASE, card.easeFactor, 0.0001)
        assertEquals(6, card.lapses)
    }

    @Test
    fun intervalIsCappedAtTheMaximum() {
        var card = SrsCard(easeFactor = 2.5, intervalDays = 300, repetitions = 5, dueEpochDay = today)
        card = Sm2Scheduler.review(card, ReviewGrade.EASY, today)

        assertEquals(Sm2Scheduler.MAX_INTERVAL_DAYS, card.intervalDays)
    }

    @Test
    fun masteredThresholdUsesTheInterval() {
        assertFalse(Sm2Scheduler.isMastered(SrsCard(intervalDays = 20, dueEpochDay = today)))
        assertTrue(Sm2Scheduler.isMastered(SrsCard(intervalDays = 21, dueEpochDay = today)))
    }

    @Test
    fun lapseAfterLongIntervalStillRestarts() {
        val mature = SrsCard(easeFactor = 2.5, intervalDays = 60, repetitions = 6, dueEpochDay = today)
        val lapsed = Sm2Scheduler.review(mature, ReviewGrade.AGAIN, today)

        assertEquals(1, lapsed.intervalDays)
        assertEquals(0, lapsed.repetitions)
        assertEquals(1, lapsed.lapses)
    }
}
