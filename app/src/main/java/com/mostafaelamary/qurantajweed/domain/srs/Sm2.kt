package com.mostafaelamary.qurantajweed.domain.srs

import kotlin.math.roundToInt

/**
 * تقييم المراجعة على مقياس SM-2 الكلاسيكي (0..5).
 * 0 = لم أتذكر، 3 = صعب، 4 = جيد، 5 = سهل.
 */
enum class ReviewGrade(val quality: Int, val arabicLabel: String) {
    AGAIN(0, "لم أتذكر"),
    HARD(3, "صعب"),
    GOOD(4, "جيد"),
    EASY(5, "سهل"),
}

/** حالة بطاقة مراجعة لآية واحدة. */
data class SrsCard(
    val easeFactor: Double = Sm2Scheduler.DEFAULT_EASE,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val dueEpochDay: Long,
)

/**
 * تنفيذ خوارزمية SM-2 (SuperMemo 2) كما وصفها Piotr Woźniak:
 *
 *  - معامل السهولة: EF' = EF + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))، بحد أدنى 1.3
 *  - إذا كان التقييم أقل من 3: تُصفَّر مرات التكرار ويُعاد ضبط الفاصل إلى يوم واحد، وتُحتسب "زلة"
 *  - وإلا: التكرار الأول = يوم، الثاني = ٦ أيام، وما بعده = الفاصل السابق × معامل السهولة الجديد
 *
 * كل الدوال نقية وتعمل على أرقام الأيام (epochDay) لتسهيل الاختبار.
 */
object Sm2Scheduler {

    const val MIN_EASE = 1.3
    const val DEFAULT_EASE = 2.5
    const val MAX_INTERVAL_DAYS = 365
    const val LAPSE_INTERVAL_DAYS = 1
    const val FIRST_INTERVAL_DAYS = 1
    const val SECOND_INTERVAL_DAYS = 6

    /** عتبة اعتبار الآية "متقنة" في الإحصائيات. */
    const val MASTERED_INTERVAL_DAYS = 21

    fun newCard(today: Long): SrsCard = SrsCard(dueEpochDay = today)

    fun easeAfter(ease: Double, grade: ReviewGrade): Double {
        val q = grade.quality
        val delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        return (ease + delta).coerceAtLeast(MIN_EASE)
    }

    /** يطبّق تقييماً على بطاقة ويعيد الحالة الجديدة. */
    fun review(card: SrsCard, grade: ReviewGrade, today: Long): SrsCard {
        val newEase = easeAfter(card.easeFactor, grade)

        if (grade.quality < 3) {
            return card.copy(
                easeFactor = newEase,
                intervalDays = LAPSE_INTERVAL_DAYS,
                repetitions = 0,
                lapses = card.lapses + 1,
                dueEpochDay = today + LAPSE_INTERVAL_DAYS,
            )
        }

        val repetitions = card.repetitions + 1
        val interval = when (repetitions) {
            1 -> FIRST_INTERVAL_DAYS
            2 -> SECOND_INTERVAL_DAYS
            else -> (card.intervalDays * newEase).roundToInt().coerceAtLeast(1)
        }.coerceAtMost(MAX_INTERVAL_DAYS)

        return card.copy(
            easeFactor = newEase,
            intervalDays = interval,
            repetitions = repetitions,
            dueEpochDay = today + interval,
        )
    }

    fun isMastered(card: SrsCard): Boolean = card.intervalDays >= MASTERED_INTERVAL_DAYS
}
