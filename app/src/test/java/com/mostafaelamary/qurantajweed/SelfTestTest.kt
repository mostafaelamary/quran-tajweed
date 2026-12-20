package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import com.mostafaelamary.qurantajweed.ui.reader.ReaderViewModel
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.domain.srs.Sm2Scheduler
import com.mostafaelamary.qurantajweed.domain.srs.SrsCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** التسميع الذاتي يجب أن يحرّك جدول SM-2 فعلاً، لا أن يبقى تمريناً منفصلاً. */
class SelfTestTest {

    private val today = 20_000L

    @Test
    fun correctMapsToGoodAndWrongMapsToAgain() {
        assertEquals(ReviewGrade.GOOD, SelfTestMark.CORRECT.grade)
        assertEquals(ReviewGrade.AGAIN, SelfTestMark.WRONG.grade)
        assertEquals(SelfTestMark.CORRECT, SelfTestMark.fromCorrect(true))
        assertEquals(SelfTestMark.WRONG, SelfTestMark.fromCorrect(false))
    }

    @Test
    fun correctAnswerGrowsTheInterval() {
        val fresh = Sm2Scheduler.newCard(today)
        val first = Sm2Scheduler.review(fresh, SelfTestMark.CORRECT.grade, today)
        assertEquals(1, first.intervalDays)
        assertEquals(1, first.repetitions)

        val second = Sm2Scheduler.review(first, SelfTestMark.CORRECT.grade, today + 1)
        assertEquals(6, second.intervalDays)

        val third = Sm2Scheduler.review(second, SelfTestMark.CORRECT.grade, today + 7)
        assertTrue("الفاصل يجب أن يطول بعد المراجعة الثالثة", third.intervalDays > 6)
        assertEquals(0, third.lapses)
    }

    @Test
    fun wrongAnswerResetsToTomorrowAndCountsALapse() {
        val mature = SrsCard(easeFactor = 2.5, intervalDays = 30, repetitions = 5, lapses = 0, dueEpochDay = today)
        val after = Sm2Scheduler.review(mature, SelfTestMark.WRONG.grade, today)
        assertEquals(1, after.intervalDays)
        assertEquals(0, after.repetitions)
        assertEquals(1, after.lapses)
        assertEquals(today + 1, after.dueEpochDay)
        assertTrue("معامل السهولة ينقص مع الخطأ", after.easeFactor < mature.easeFactor)
    }

    @Test
    fun recoveryAfterWrongStartsOverFromOneDay() {
        val mature = SrsCard(easeFactor = 2.5, intervalDays = 30, repetitions = 5, lapses = 0, dueEpochDay = today)
        val afterWrong = Sm2Scheduler.review(mature, SelfTestMark.WRONG.grade, today)
        val afterCorrect = Sm2Scheduler.review(afterWrong, SelfTestMark.CORRECT.grade, today + 1)
        assertEquals(1, afterCorrect.intervalDays)
        assertEquals(1, afterCorrect.repetitions)
        assertEquals(today + 2, afterCorrect.dueEpochDay)
    }

    @Test
    fun easeNeverFallsBelowTheFloor() {
        var card = SrsCard(easeFactor = 1.31, intervalDays = 3, repetitions = 2, lapses = 0, dueEpochDay = today)
        repeat(5) { card = Sm2Scheduler.review(card, SelfTestMark.WRONG.grade, today) }
        assertTrue(card.easeFactor >= Sm2Scheduler.MIN_EASE)
    }

    private fun isHidden(selfTest: Boolean, alternateWords: Boolean, index: Int): Boolean =
        selfTest && ReaderViewModel.isHiddenIndex(alternateWords, index)

    @Test
    fun wordCoverageHidesEverythingOrEveryOtherWord() {
        // خارج وضع التسميع: لا شيء مخفي
        assertTrue(!isHidden(selfTest = false, alternateWords = false, index = 0))
        assertTrue(!isHidden(selfTest = false, alternateWords = true, index = 0))

        // إخفاء كل الكلمات
        assertTrue(isHidden(selfTest = true, alternateWords = false, index = 0))
        assertTrue(isHidden(selfTest = true, alternateWords = false, index = 7))

        // إخفاء كلمة من كل كلمتين: الزوجية مخفية والفردية ظاهرة
        assertTrue(isHidden(selfTest = true, alternateWords = true, index = 0))
        assertTrue(!isHidden(selfTest = true, alternateWords = true, index = 1))
        assertTrue(isHidden(selfTest = true, alternateWords = true, index = 4))
    }
}
