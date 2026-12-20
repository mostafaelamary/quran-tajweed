package com.mostafaelamary.qurantajweed.domain.srs

/**
 * نتيجة التسميع الذاتي من شاشة القراءة: المستخدم يخفي الآية، يتلوها من حفظه،
 * ثم يكشفها ويحكم على نفسه. الحكم يُترجم إلى تقييم SM-2 حتى تُحرّك المراجعةَ
 * فعلاً بدل أن يبقى التسميع تمريناً منفصلاً.
 *
 * - صحيح → GOOD (4): تُحتسب مراجعة ناجحة ويطول الفاصل.
 * - خطأ  → AGAIN (0): تُصفَّر البطاقة وتعود غداً.
 */
enum class SelfTestMark(val arabicLabel: String, val grade: ReviewGrade) {
    CORRECT("صحيح", ReviewGrade.GOOD),
    WRONG("خطأ", ReviewGrade.AGAIN);

    companion object {
        fun fromCorrect(correct: Boolean): SelfTestMark = if (correct) CORRECT else WRONG
    }
}
