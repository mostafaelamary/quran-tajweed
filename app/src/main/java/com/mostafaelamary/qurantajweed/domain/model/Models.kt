package com.mostafaelamary.qurantajweed.domain.model

import com.mostafaelamary.qurantajweed.core.VerseKey

enum class RevelationType(val arabicLabel: String) {
    MECCAN("مكية"),
    MEDINAN("مدنية"),
}

data class Surah(
    val index: Int,
    val name: String,
    val englishName: String,
    val ayahCount: Int,
    val revelationType: RevelationType,
    val revelationOrder: Int,
)

data class Ayah(
    val surah: Int,
    val ayah: Int,
    val text: String,
    val juz: Int,
    val page: Int,
    val globalIndex: Int,
) {
    val key: VerseKey get() = VerseKey(surah, ayah)
}

data class JuzInfo(
    val index: Int,
    val startSurah: Int,
    val startAyah: Int,
    val surahName: String,
) {
    val arabicOrdinal: String get() = JUZ_ORDINALS.getOrElse(index - 1) { index.toString() }
    val title: String get() = "الجزء $arabicOrdinal"
}

val JUZ_ORDINALS: List<String> = listOf(
    "الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس", "السابع", "الثامن", "التاسع", "العاشر",
    "الحادي عشر", "الثاني عشر", "الثالث عشر", "الرابع عشر", "الخامس عشر", "السادس عشر", "السابع عشر",
    "الثامن عشر", "التاسع عشر", "العشرون", "الحادي والعشرون", "الثاني والعشرون", "الثالث والعشرون",
    "الرابع والعشرون", "الخامس والعشرون", "السادس والعشرون", "السابع والعشرون", "الثامن والعشرون",
    "التاسع والعشرون", "الثلاثون",
)
