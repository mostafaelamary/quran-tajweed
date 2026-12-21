package com.mostafaelamary.qurantajweed.domain.session

/**
 * نوع العنصر داخل جلسة محدودة الوقت. الترتيب هنا هو ترتيب الأولوية نفسه:
 * المستحق المتأخر أولاً، ثم الحفظ الجديد، ثم مراجعة إضافية من غير المستحق.
 */
enum class SessionItemKind(val arabicLabel: String) {
    OVERDUE_REVIEW("مراجعة مستحقة"),
    NEW_MEMORIZATION("حفظ جديد"),
    EXTRA_REVIEW("مراجعة إضافية"),
}

/** إشارة إلى آية داخل الجلسة. */
data class SessionVerse(val surah: Int, val ayah: Int)

/** عنصر واحد في الجلسة مع تقدير وقته بالثواني. */
data class SessionItem(
    val kind: SessionItemKind,
    val surah: Int,
    val ayah: Int,
    val estimatedSeconds: Int,
)

/**
 * جلسة مبنية على ميزانية وقت: مجموع تقديرات عناصرها لا يتجاوز [budgetSeconds] أبداً.
 * المنطق نقي ولا يعرف شيئاً عن قاعدة البيانات ولا عن الواجهة.
 */
data class SessionPlan(
    val minutes: Int,
    val budgetSeconds: Int,
    val items: List<SessionItem>,
) {
    val estimatedSeconds: Int get() = items.sumOf { it.estimatedSeconds }

    /** الوقت الذي بقي بلا استخدام داخل الميزانية. */
    val remainingSeconds: Int get() = (budgetSeconds - estimatedSeconds).coerceAtLeast(0)

    val isEmpty: Boolean get() = items.isEmpty()

    fun countOf(kind: SessionItemKind): Int = items.count { it.kind == kind }

    val overdueCount: Int get() = countOf(SessionItemKind.OVERDUE_REVIEW)
    val newCount: Int get() = countOf(SessionItemKind.NEW_MEMORIZATION)
    val extraCount: Int get() = countOf(SessionItemKind.EXTRA_REVIEW)

    /** كل ما يُقيَّم بـ SM-2 داخل الجلسة: المستحق والإضافي. */
    val reviewCount: Int get() = overdueCount + extraCount
}

/**
 * يبني جلسة على قدر وقت المستخدم من المرشحين المتاحين.
 *
 * التقديرات صريحة ومعلنة في الكود والواجهة، لا تُخفى:
 *  - مراجعة آية مستحقة: ٢٥ ثانية (تذكّر ثم تقييم)
 *  - حفظ آية جديدة: ٦٠ ثانية (قراءة أولى وترديد)
 *  - مراجعة إضافية لآية غير مستحقة: ٢٠ ثانية
 *
 * الترتيب إلزامي: تُملأ الجلسة من المستحق المتأخر أولاً، فإن بقي وقت جاء الحفظ الجديد،
 * فإن بقي وقت جاءت المراجعة الإضافية. لا يُقفز إلى نوع قبل استنفاد ما قبله.
 */
object SessionBuilder {

    const val SECONDS_PER_OVERDUE_REVIEW = 25
    const val SECONDS_PER_NEW_VERSE = 60
    const val SECONDS_PER_EXTRA_REVIEW = 20

    const val MIN_MINUTES = 1
    const val MAX_MINUTES = 240

    /** الأوقات التي يعرضها التطبيق في شاشة «عندي ١٠ دقايق». */
    val SUPPORTED_MINUTES: List<Int> = listOf(5, 10, 15, 30)

    /** المرشحون للجلسة، وكل قائمة مرتبة مسبقاً من المستودع حسب أولويتها. */
    data class Candidates(
        val overdue: List<SessionVerse> = emptyList(),
        val newVerses: List<SessionVerse> = emptyList(),
        val extra: List<SessionVerse> = emptyList(),
    )

    fun build(minutes: Int, candidates: Candidates): SessionPlan {
        val safeMinutes = minutes.coerceIn(MIN_MINUTES, MAX_MINUTES)
        val budgetSeconds = safeMinutes * 60
        var usedSeconds = 0
        val items = ArrayList<SessionItem>()

        fun take(kind: SessionItemKind, verses: List<SessionVerse>, secondsEach: Int) {
            for (verse in verses) {
                if (usedSeconds + secondsEach > budgetSeconds) break
                items += SessionItem(
                    kind = kind,
                    surah = verse.surah,
                    ayah = verse.ayah,
                    estimatedSeconds = secondsEach,
                )
                usedSeconds += secondsEach
            }
        }

        take(SessionItemKind.OVERDUE_REVIEW, candidates.overdue, SECONDS_PER_OVERDUE_REVIEW)
        take(SessionItemKind.NEW_MEMORIZATION, candidates.newVerses, SECONDS_PER_NEW_VERSE)
        take(SessionItemKind.EXTRA_REVIEW, candidates.extra, SECONDS_PER_EXTRA_REVIEW)

        return SessionPlan(minutes = safeMinutes, budgetSeconds = budgetSeconds, items = items)
    }

    fun estimateSeconds(kind: SessionItemKind): Int = when (kind) {
        SessionItemKind.OVERDUE_REVIEW -> SECONDS_PER_OVERDUE_REVIEW
        SessionItemKind.NEW_MEMORIZATION -> SECONDS_PER_NEW_VERSE
        SessionItemKind.EXTRA_REVIEW -> SECONDS_PER_EXTRA_REVIEW
    }
}
