package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.core.ArabicText
import com.mostafaelamary.qurantajweed.core.TimeFormat
import com.mostafaelamary.qurantajweed.core.VerseKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicTextTest {

    @Test
    fun stripsTashkeel() {
        val uthmani = "\u0628\u0650\u0633\u0652\u0645\u0650 \u0671\u0644\u0644\u064e\u0651\u0647\u0650"
        assertEquals("\u0628\u0633\u0645 \u0671\u0644\u0644\u0647", ArabicText.stripTashkeel(uthmani))
    }

    @Test
    fun normalizesAlefForSearch() {
        val ayah = "\u0671\u0644\u0631\u064e\u0651\u062d\u0652\u0645\u064e\u0670\u0646\u0650"
        assertEquals("\u0627\u0644\u0631\u062d\u0645\u0646", ArabicText.normalizeForSearch(ayah))
    }

    @Test
    fun unifiesTaaMarbutaAndAlefMaqsura() {
        assertEquals("\u0631\u062d\u0645\u0647", ArabicText.normalizeForSearch("\u0631\u062d\u0645\u0629"))
        assertEquals("\u0647\u062f\u064a", ArabicText.normalizeForSearch("\u0647\u062f\u0649"))
    }

    @Test
    fun searchIgnoresDiacriticsOnBothSides() {
        val haystack = ArabicText.normalizeForSearch(
            "\u0627\u0644\u0652\u062d\u064e\u0645\u0652\u062f\u064f \u0644\u0650\u0644\u064e\u0651\u0647\u0650"
        )
        assertTrue(ArabicText.containsNormalized(haystack, "\u0627\u0644\u062d\u0645\u062f"))
        assertFalse(ArabicText.containsNormalized(haystack, "\u0627\u0644\u0634\u0643\u0631"))
    }

    @Test
    fun blankQueryMatchesNothing() {
        assertFalse(ArabicText.containsNormalized("\u0627\u0644\u062d\u0645\u062f", "   "))
    }
}

class ArabicDigitsTest {

    @Test
    fun convertsNumbersToArabicIndic() {
        assertEquals("\u0661\u0662\u0663", ArabicDigits.toArabic(123))
        assertEquals("\u0660", ArabicDigits.toArabic(0))
    }

    @Test
    fun convertsDigitsInsideMixedText() {
        assertEquals("\u0662\u0665\u0665 kbps", ArabicDigits.toArabic("255 kbps"))
    }
}

class VerseKeyTest {

    @Test
    fun parsesValidKey() {
        val key = VerseKey.parse("2:255")
        assertEquals(2, key?.surah)
        assertEquals(255, key?.ayah)
    }

    @Test
    fun rejectsInvalidKeys() {
        assertNull(VerseKey.parse("115:1"))
        assertNull(VerseKey.parse("2:0"))
        assertNull(VerseKey.parse("abc"))
        assertNull(VerseKey.parse("2:255:3"))
    }

    @Test
    fun formatsArabicLabel() {
        assertEquals("\u0662:\u0662\u0665\u0665", VerseKey(2, 255).arabicLabel())
        assertEquals("2:255", VerseKey(2, 255).toString())
    }
}

class TimeFormatTest {

    @Test
    fun formatsDurations() {
        assertEquals("\u0660:\u0660\u0660", TimeFormat.duration(0))
        assertEquals("\u0660:\u0660\u0665", TimeFormat.duration(5_000))
        assertEquals("\u0661:\u0660\u0665", TimeFormat.duration(65_000))
        assertEquals("\u0661\u0660:\u0660\u0660", TimeFormat.duration(600_000))
    }
}
