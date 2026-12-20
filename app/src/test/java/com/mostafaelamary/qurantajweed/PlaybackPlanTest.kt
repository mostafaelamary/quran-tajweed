package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.playback.PlaybackPlanBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackPlanBuilderTest {

    @Test
    fun buildsSingleAyah() {
        val plan = PlaybackPlanBuilder.build(
            surah = 1,
            fromAyah = 1,
            toAyah = 1,
            ayahCountInSurah = 7,
        )
        assertEquals(1, plan.size)
        assertEquals(1, plan.ayahAt(0))
        assertEquals(1, plan.fromAyah)
        assertEquals(1, plan.toAyah)
        assertFalse(plan.loopRange)
    }

    @Test
    fun buildsRangeInOrder() {
        val plan = PlaybackPlanBuilder.build(
            surah = 2,
            fromAyah = 3,
            toAyah = 6,
            ayahCountInSurah = 286,
        )
        assertEquals(listOf(3, 4, 5, 6), plan.items.map { it.ayah })
        assertEquals(4, plan.size)
    }

    @Test
    fun repeatsEachAyahInOrder() {
        val plan = PlaybackPlanBuilder.build(
            surah = 2,
            fromAyah = 1,
            toAyah = 2,
            repeatPerAyah = 3,
            ayahCountInSurah = 286,
        )
        assertEquals(listOf(1, 1, 1, 2, 2, 2), plan.items.map { it.ayah })
        assertEquals(listOf(0, 1, 2, 0, 1, 2), plan.items.map { it.repeatIndex })
        assertEquals(6, plan.size)
    }

    @Test
    fun clampsRangeToSurahLength() {
        val plan = PlaybackPlanBuilder.build(
            surah = 1,
            fromAyah = 5,
            toAyah = 99,
            ayahCountInSurah = 7,
        )
        assertEquals(5, plan.fromAyah)
        assertEquals(7, plan.toAyah)
        assertEquals(3, plan.size)
    }

    @Test
    fun clampsInvalidInputInsteadOfFailing() {
        val plan = PlaybackPlanBuilder.build(
            surah = 1,
            fromAyah = 0,
            toAyah = -4,
            repeatPerAyah = 0,
            ayahCountInSurah = 7,
        )
        assertEquals(1, plan.fromAyah)
        assertEquals(1, plan.toAyah)
        assertEquals(1, plan.size)
    }

    @Test
    fun capsRepeatAtMaximum() {
        val plan = PlaybackPlanBuilder.build(
            surah = 1,
            fromAyah = 1,
            toAyah = 1,
            repeatPerAyah = 999,
            ayahCountInSurah = 7,
        )
        assertEquals(PlaybackPlanBuilder.MAX_REPEAT, plan.size)
    }

    @Test
    fun keepsLoopFlag() {
        val plan = PlaybackPlanBuilder.build(
            surah = 1,
            fromAyah = 1,
            toAyah = 7,
            loopRange = true,
            ayahCountInSurah = 7,
        )
        assertTrue(plan.loopRange)
        assertEquals(7, plan.size)
    }

    @Test
    fun findsIndexOfAyah() {
        val plan = PlaybackPlanBuilder.build(
            surah = 2,
            fromAyah = 1,
            toAyah = 3,
            repeatPerAyah = 2,
            ayahCountInSurah = 286,
        )
        assertEquals(2, plan.indexOfAyah(2))
        assertEquals(-1, plan.indexOfAyah(9))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsSurahOutOfRange() {
        PlaybackPlanBuilder.build(
            surah = 115,
            fromAyah = 1,
            toAyah = 1,
            ayahCountInSurah = 7,
        )
    }
}
