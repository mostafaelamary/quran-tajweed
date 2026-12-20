package com.mostafaelamary.qurantajweed.domain.stats

/**
 * حسابات الإحصائيات: أيام متتالية، نسبة الإتقان، ونشاط آخر أسبوع.
 * دوال نقية تُختبر بلا قاعدة بيانات.
 */
object StatsCalculator {

    /**
     * عدد الأيام المتتالية التي راجع فيها المستخدم، منتهيةً باليوم [today]
     * أو بالأمس (حتى لا تنكسر السلسلة قبل أن ينتهي اليوم).
     */
    fun streakDays(reviewedDays: Collection<Long>, today: Long): Int {
        if (reviewedDays.isEmpty()) return 0
        val days = reviewedDays.toSortedSet()
        var anchor = when {
            days.contains(today) -> today
            days.contains(today - 1) -> today - 1
            else -> return 0
        }
        var streak = 0
        while (days.contains(anchor)) {
            streak++
            anchor--
        }
        return streak
    }

    /** نسبة الإتقان: البطاقات التي بلغ فاصلها عتبة الإتقان من إجمالي البطاقات. */
    fun masteryPercent(intervals: Collection<Int>, masteredThreshold: Int): Int {
        if (intervals.isEmpty()) return 0
        val mastered = intervals.count { it >= masteredThreshold }
        return ((mastered * 100.0) / intervals.size).toInt()
    }

    /** عدد المراجعات لكل يوم في آخر [days] يوماً، من الأقدم إلى اليوم. */
    fun lastDaysActivity(reviewTimestamps: Collection<Long>, today: Long, days: Int): List<Pair<Long, Int>> {
        if (days <= 0) return emptyList()
        val counts = reviewTimestamps.groupingBy { it }.eachCount()
        return (days - 1 downTo 0).map { offset ->
            val day = today - offset
            day to (counts[day] ?: 0)
        }
    }
}
