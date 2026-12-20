package com.mostafaelamary.qurantajweed.domain.plan

/** موضع في المصحف. */
data class QuranCursor(val surah: Int, val ayah: Int)

/** مقطع الحفظ المقرَّر في يوم واحد: لا يتجاوز حدود السورة. */
data class DailyAssignment(val surah: Int, val fromAyah: Int, val toAyah: Int) {
    val verseCount: Int get() = toAyah - fromAyah + 1
}

/**
 * يبني خطة الحفظ اليومية من موضع المؤشر وعدد الآيات في اليوم.
 * المنطق نقي بالكامل: يأخذ عدد آيات كل سورة كمدخل ولا يعرف شيئاً عن قاعدة البيانات.
 */
object DailyPlanBuilder {

    const val MIN_VERSES_PER_DAY = 1
    const val MAX_VERSES_PER_DAY = 30

    /**
     * المقطع المقرَّر اليوم بدءاً من [cursor]. يعيد null إذا انتهى المصحف.
     * لا يمتد المقطع إلى سورة تالية: إن بقي في السورة أقل من العدد المطلوب يُؤخذ الباقي.
     */
    fun assignmentFor(cursor: QuranCursor, versesPerDay: Int, ayahCounts: Map<Int, Int>): DailyAssignment? {
        val surah = cursor.surah.coerceIn(1, 114)
        if (surah !in ayahCounts) return null
        val ayahCount = ayahCounts[surah] ?: return null
        val from = cursor.ayah.coerceIn(1, ayahCount)
        val requested = versesPerDay.coerceIn(MIN_VERSES_PER_DAY, MAX_VERSES_PER_DAY)
        val to = (from + requested - 1).coerceAtMost(ayahCount)
        return DailyAssignment(surah = surah, fromAyah = from, toAyah = to)
    }

    /** الموضع التالي بعد إتمام مقطع اليوم. */
    fun advance(cursor: QuranCursor, assignment: DailyAssignment, ayahCounts: Map<Int, Int>): QuranCursor {
        val ayahCount = ayahCounts[assignment.surah] ?: return cursor
        return if (assignment.toAyah >= ayahCount) {
            QuranCursor(surah = assignment.surah + 1, ayah = 1)
        } else {
            QuranCursor(surah = assignment.surah, ayah = assignment.toAyah + 1)
        }
    }

    fun isFinished(cursor: QuranCursor): Boolean = cursor.surah > 114
}
