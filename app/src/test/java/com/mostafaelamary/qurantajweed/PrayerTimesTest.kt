package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.prayer.Prayer
import com.mostafaelamary.qurantajweed.domain.prayer.PrayerTimesCalculator
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * حساب المواقيت: يُقارن بمرجع aladhan لطريقة الهيئة المصرية العامة للمساحة
 * على أسيوط يوم ٢٤ ديسمبر ٢٠٢٦ (٠٥:١٢ ٠٦:٤٢ ١١:٥٥ ١٤:٤٨ ١٧:٠٨ ١٨:٢٨).
 */
class PrayerTimesTest {

    private fun schedule(date: LocalDate = LocalDate.of(2026, 12, 24)) =
        PrayerTimesCalculator.forDate(date)

    @Test
    fun assiutMatchesTheEgyptianAuthorityReference() {
        val s = schedule()

        assertEquals("05:12", s.of(Prayer.FAJR)?.label)
        assertEquals("06:42", s.of(Prayer.SUNRISE)?.label)
        assertEquals("11:55", s.of(Prayer.DHUHR)?.label)
        assertEquals("14:48", s.of(Prayer.ASR)?.label)
        assertEquals("17:07", s.of(Prayer.MAGHRIB)?.label)
        assertEquals("18:28", s.of(Prayer.ISHA)?.label)
    }

    @Test
    fun prayersComeInTheRightOrder() {
        val moments = schedule().moments.map { it.hour * 60 + it.minute }

        assertEquals(moments.sorted(), moments)
    }

    @Test
    fun summerShiftsFajrEarlierAndIshaLater() {
        val june = schedule(LocalDate.of(2026, 6, 21))
        val december = schedule()

        val juneFajr = june.of(Prayer.FAJR)!!.let { it.hour * 60 + it.minute }
        val decFajr = december.of(Prayer.FAJR)!!.let { it.hour * 60 + it.minute }
        assertTrue("فجر يونيو يجب أن يكون أبكر من فجر ديسمبر", juneFajr < decFajr)

        val juneIsha = june.of(Prayer.ISHA)!!.let { it.hour * 60 + it.minute }
        val decIsha = december.of(Prayer.ISHA)!!.let { it.hour * 60 + it.minute }
        assertTrue("عشاء يونيو يجب أن يكون متأخراً عن عشاء ديسمبر", juneIsha > decIsha)
    }

    @Test
    fun everyMomentIsAValidClockTime() {
        schedule().moments.forEach { moment ->
            assertTrue(moment.hour in 0..23)
            assertTrue(moment.minute in 0..59)
        }
    }

    @Test
    fun fivePrayersWithoutSunrise() {
        val prayers = schedule().prayers.map { it.prayer }

        assertEquals(listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA), prayers)
    }
}
