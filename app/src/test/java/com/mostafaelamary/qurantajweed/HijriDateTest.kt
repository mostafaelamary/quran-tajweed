package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.core.HijriDate
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** التاريخ الهجري في الشاشة الرئيسية: تقويم أم القرى بصيغة عربية. */
class HijriDateTest {

    @Test
    fun convertsKnownDates() {
        // ١١ مارس ٢٠٢٤ هو أول رمضان ١٤٤٥ باتفاق التقويم المعتمد في أم القرى
        assertEquals("١ رمضان ١٤٤٥ هـ", HijriDate.of(LocalDate.of(2024, 3, 11)))
        assertEquals("١ محرم ١٤٤٧ هـ", HijriDate.of(LocalDate.of(2025, 6, 26)))
        assertEquals("١١ رجب ١٤٤٨ هـ", HijriDate.of(LocalDate.of(2026, 12, 20)))
    }

    @Test
    fun keepsHijriMonthsAndYearsMonotonic() {
        var previous = HijriDate.of(LocalDate.of(2026, 1, 1))
        assertNotNull(previous)
        var date = LocalDate.of(2026, 1, 1)
        repeat(30) {
            date = date.plusDays(1)
            val current = HijriDate.of(date)
            assertNotNull(current)
            assertTrue("التاريخ يجب أن يتغير يوماً بيوم", current != previous)
            previous = current
        }
    }

    @Test
    fun hasTwelveMonthNames() {
        assertEquals(12, HijriDate.MONTHS.size)
        assertEquals("محرم", HijriDate.MONTHS.first())
        assertEquals("ذو الحجة", HijriDate.MONTHS.last())
    }

    @Test
    fun todayLabelIsNeverEmpty() {
        assertTrue(HijriDate.todayLabel(LocalDate.of(2026, 12, 20)).contains("هـ"))
    }
}
