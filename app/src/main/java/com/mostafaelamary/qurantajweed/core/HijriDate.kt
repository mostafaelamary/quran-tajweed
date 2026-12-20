package com.mostafaelamary.qurantajweed.core

import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.temporal.ChronoField

/**
 * التاريخ الهجري (تقويم أم القرى) بصيغة عربية مقروءة، مثل: ١١ رجب ١٤٤٨ هـ.
 * يعتمد على java.time.chrono.HijrahChronology المتوفر في أندرويد 26 وما بعده،
 * وإن تعذّر لأي سبب يرجع إلى التاريخ الميلادي بدل أن تظهر شاشة فارغة.
 */
object HijriDate {

    val MONTHS = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة",
    )

    /** يعيد التاريخ الهجري ليوم معيّن، أو null إن لم يتوفر التقويم. */
    fun of(date: LocalDate): String? = try {
        val hijri = HijrahChronology.INSTANCE.date(date)
        val year = hijri.get(ChronoField.YEAR)
        val month = hijri.get(ChronoField.MONTH_OF_YEAR)
        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val monthName = MONTHS.getOrNull(month - 1) ?: return null
        "${ArabicDigits.toArabic(day)} $monthName ${ArabicDigits.toArabic(year)} هـ"
    } catch (error: Exception) {
        null
    }

    /** صيغة العرض لليوم الحالي، مع بديل ميلادي عند تعذّر التقويم الهجري. */
    fun todayLabel(today: LocalDate = LocalDate.now()): String =
        of(today) ?: "${ArabicDigits.toArabic(today.dayOfMonth)}/" +
            "${ArabicDigits.toArabic(today.monthValue)}/" +
            "${ArabicDigits.toArabic(today.year)} م"
}
