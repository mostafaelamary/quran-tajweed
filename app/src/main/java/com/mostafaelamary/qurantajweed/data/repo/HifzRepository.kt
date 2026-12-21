package com.mostafaelamary.qurantajweed.data.repo

import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.local.HifzDao
import com.mostafaelamary.qurantajweed.data.local.MemorizationPlanEntity
import com.mostafaelamary.qurantajweed.data.local.QuranDao
import com.mostafaelamary.qurantajweed.data.local.ReviewCardEntity
import com.mostafaelamary.qurantajweed.data.local.ReviewLogEntity
import com.mostafaelamary.qurantajweed.domain.plan.DailyAssignment
import com.mostafaelamary.qurantajweed.domain.plan.DailyPlanBuilder
import com.mostafaelamary.qurantajweed.domain.plan.QuranCursor
import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.domain.srs.Sm2Scheduler
import com.mostafaelamary.qurantajweed.domain.session.SessionBuilder
import com.mostafaelamary.qurantajweed.domain.session.SessionItemKind
import com.mostafaelamary.qurantajweed.domain.session.SessionPlan
import com.mostafaelamary.qurantajweed.domain.session.SessionVerse
import com.mostafaelamary.qurantajweed.domain.srs.SrsCard
import com.mostafaelamary.qurantajweed.domain.stats.StatsCalculator
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** بطاقة مراجعة مع نص الآية جاهزاً للعرض. */
data class ReviewItem(
    val cardId: Long,
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val text: String,
    val intervalDays: Int,
    val repetitions: Int,
)

/** إحصائيات الحفظ. */
data class HifzStats(
    val streakDays: Int = 0,
    val memorizedVerses: Int = 0,
    val masteryPercent: Int = 0,
    val dueToday: Int = 0,
    val reviewsToday: Int = 0,
    val activity: List<Pair<Long, Int>> = emptyList(),
)

/** عنصر جلسة محدودة الوقت مع نص الآية جاهزاً للعرض. */
data class SessionItemView(
    val kind: SessionItemKind,
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val text: String,
    val estimatedSeconds: Int,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
)

/** جلسة «عندي ١٠ دقايق»: خطة نقية + عناصرها بنصوصها. */
data class TimeBudgetSession(
    val plan: SessionPlan,
    val items: List<SessionItemView>,
)

/** حالة شاشة الحفظ: الخطة + مقطع اليوم + عدد المراجعات المستحقة. */
data class HifzOverview(
    val plan: MemorizationPlanEntity? = null,
    val todayAssignment: DailyAssignment? = null,
    val todaySurahName: String = "",
    val dueCount: Int = 0,
    val memorizedVerses: Int = 0,
    val finishedMushaf: Boolean = false,
)

@Singleton
class HifzRepository @Inject constructor(
    private val hifzDao: HifzDao,
    private val quranDao: QuranDao,
) {

    companion object {
        /** أقصى عدد بطاقات غير مستحقة تُجمع للمراجعة الإضافية. */
        const val EXTRA_REVIEW_POOL = 40

        /** نوع السجل الذي يوثّق حفظ آية جديدة، ليدخل في نشاط اليوم والإحصائيات. */
        const val MEMORIZED_GRADE = "MEMORIZED"

        fun today(): Long = LocalDate.now().toEpochDay()
    }

    fun overview(): Flow<HifzOverview> {
        val today = today()
        return combine(
            hifzDao.plan(),
            quranDao.surahs(),
            hifzDao.dueCount(today),
            hifzDao.memorizedCount(),
        ) { plan, surahs, due, memorized ->
            if (plan == null) {
                HifzOverview(dueCount = due, memorizedVerses = memorized)
            } else {
                val counts = surahs.associate { it.index to it.ayahCount }
                val cursor = QuranCursor(plan.cursorSurah, plan.cursorAyah)
                val assignment = DailyPlanBuilder.assignmentFor(cursor, plan.versesPerDay, counts)
                HifzOverview(
                    plan = plan,
                    todayAssignment = assignment,
                    todaySurahName = surahs.firstOrNull { it.index == (assignment?.surah ?: plan.cursorSurah) }?.name ?: "",
                    dueCount = due,
                    memorizedVerses = memorized,
                    finishedMushaf = DailyPlanBuilder.isFinished(cursor),
                )
            }
        }
    }

    suspend fun currentPlan(): MemorizationPlanEntity? = hifzDao.planOnce()

    suspend fun savePlan(
        startSurah: Int,
        startAyah: Int,
        versesPerDay: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
    ) {
        val now = System.currentTimeMillis()
        val existing = hifzDao.planOnce()
        hifzDao.savePlan(
            MemorizationPlanEntity(
                startSurah = startSurah,
                startAyah = startAyah,
                versesPerDay = versesPerDay.coerceIn(
                    DailyPlanBuilder.MIN_VERSES_PER_DAY,
                    DailyPlanBuilder.MAX_VERSES_PER_DAY,
                ),
                cursorSurah = if (existing == null) startSurah else existing.cursorSurah,
                cursorAyah = if (existing == null) startAyah else existing.cursorAyah,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour.coerceIn(0, 23),
                reminderMinute = reminderMinute.coerceIn(0, 59),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            )
        )
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        val plan = hifzDao.planOnce() ?: return
        hifzDao.savePlan(
            plan.copy(
                reminderEnabled = enabled,
                reminderHour = hour.coerceIn(0, 23),
                reminderMinute = minute.coerceIn(0, 59),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    /**
     * يسجّل إتمام حفظ مقطع اليوم: ينشئ بطاقة SM-2 لكل آية جديدة ويقدّم مؤشر الخطة.
     * يعيد عدد الآيات المضافة.
     */
    suspend fun completeTodayAssignment(): Int {
        val plan = hifzDao.planOnce() ?: return 0
        val surahs = quranDao.surahsOnce()
        val counts = surahs.associate { it.index to it.ayahCount }
        val cursor = QuranCursor(plan.cursorSurah, plan.cursorAyah)
        val assignment = DailyPlanBuilder.assignmentFor(cursor, plan.versesPerDay, counts) ?: return 0
        val today = today()
        val now = System.currentTimeMillis()

        var added = 0
        for (ayah in assignment.fromAyah..assignment.toAyah) {
            if (hifzDao.card(assignment.surah, ayah) != null) continue
            val inserted = hifzDao.insertCard(
                ReviewCardEntity(
                    surah = assignment.surah,
                    ayah = ayah,
                    easeFactor = Sm2Scheduler.DEFAULT_EASE,
                    intervalDays = 0,
                    repetitions = 0,
                    lapses = 0,
                    // أول مراجعة في اليوم التالي للحفظ
                    dueEpochDay = today + 1,
                    lastReviewedEpochDay = null,
                    createdAt = now,
                )
            )
            if (inserted > 0) added++
        }

        val next = DailyPlanBuilder.advance(cursor, assignment, counts)
        hifzDao.savePlan(
            plan.copy(
                cursorSurah = next.surah,
                cursorAyah = next.ayah,
                updatedAt = now,
            )
        )
        return added
    }

    suspend fun dueItems(day: Long = today()): List<ReviewItem> {
        val cards = hifzDao.dueCards(day)
        if (cards.isEmpty()) return emptyList()
        val names = quranDao.surahsOnce().associate { it.index to it.name }
        return cards.mapNotNull { card ->
            val ayah = quranDao.ayah(card.surah, card.ayah) ?: return@mapNotNull null
            ReviewItem(
                cardId = card.id,
                surah = card.surah,
                surahName = names[card.surah] ?: ArabicDigits.toArabic(card.surah),
                ayah = card.ayah,
                text = ayah.text,
                intervalDays = card.intervalDays,
                repetitions = card.repetitions,
            )
        }
    }

    /** يطبّق تقييم SM-2 على بطاقة ويسجّل المراجعة. */
    suspend fun grade(cardId: Long, surah: Int, ayah: Int, grade: ReviewGrade): SrsCard? {
        val entity = hifzDao.card(surah, ayah) ?: return null
        val today = today()
        val before = SrsCard(
            easeFactor = entity.easeFactor,
            intervalDays = entity.intervalDays,
            repetitions = entity.repetitions,
            lapses = entity.lapses,
            dueEpochDay = entity.dueEpochDay,
        )
        val after = Sm2Scheduler.review(before, grade, today)
        hifzDao.updateCard(
            entity.copy(
                easeFactor = after.easeFactor,
                intervalDays = after.intervalDays,
                repetitions = after.repetitions,
                lapses = after.lapses,
                dueEpochDay = after.dueEpochDay,
                lastReviewedEpochDay = today,
            )
        )
        hifzDao.insertLog(
            ReviewLogEntity(
                cardId = entity.id,
                surah = surah,
                ayah = ayah,
                grade = grade.name,
                reviewedAtEpochDay = today,
                reviewedAtMillis = System.currentTimeMillis(),
                previousInterval = before.intervalDays,
                newInterval = after.intervalDays,
            )
        )
        return after
    }

    /**
     * تسميع ذاتي من شاشة القراءة: يضمن وجود بطاقة للآية ثم يطبّق تقييمها.
     * صحيح = GOOD، خطأ = AGAIN، فيتحرك جدول المراجعة فعلاً.
     */
    suspend fun markSelfTest(surah: Int, ayah: Int, mark: SelfTestMark): SrsCard {
        val today = today()
        var entity = hifzDao.card(surah, ayah)
        if (entity == null) {
            hifzDao.insertCard(
                ReviewCardEntity(
                    surah = surah,
                    ayah = ayah,
                    easeFactor = Sm2Scheduler.DEFAULT_EASE,
                    intervalDays = 0,
                    repetitions = 0,
                    lapses = 0,
                    dueEpochDay = today,
                    lastReviewedEpochDay = null,
                    createdAt = System.currentTimeMillis(),
                )
            )
            entity = hifzDao.card(surah, ayah)
        }
        if (entity == null) return Sm2Scheduler.newCard(today)

        val before = SrsCard(
            easeFactor = entity.easeFactor,
            intervalDays = entity.intervalDays,
            repetitions = entity.repetitions,
            lapses = entity.lapses,
            dueEpochDay = entity.dueEpochDay,
        )
        val after = Sm2Scheduler.review(before, mark.grade, today)
        hifzDao.updateCard(
            entity.copy(
                easeFactor = after.easeFactor,
                intervalDays = after.intervalDays,
                repetitions = after.repetitions,
                lapses = after.lapses,
                dueEpochDay = after.dueEpochDay,
                lastReviewedEpochDay = today,
            )
        )
        hifzDao.insertLog(
            ReviewLogEntity(
                cardId = entity.id,
                surah = surah,
                ayah = ayah,
                grade = mark.grade.name,
                reviewedAtEpochDay = today,
                reviewedAtMillis = System.currentTimeMillis(),
                previousInterval = before.intervalDays,
                newInterval = after.intervalDays,
            )
        )
        return after
    }

    /** عدد الآيات التي راجعها أو سمّعها اليوم (بلا تكرار). */
    fun todayVerses(): Flow<Int> = hifzDao.versesOn(today())

    /**
     * يبني جلسة على قدر وقت المستخدم من المتاح فعلاً في قاعدة البيانات:
     * بطاقات مستحقة مرتبة بالأكثر تأخراً، ثم مقطع الحفظ الجديد من مؤشر الخطة،
     * ثم بطاقات غير مستحقة الأقرب استحقاقاً للمراجعة الإضافية.
     */
    suspend fun buildTimeBudgetSession(minutes: Int): TimeBudgetSession {
        val today = today()
        val surahs = quranDao.surahsOnce()
        val ayahCounts = surahs.associate { it.index to it.ayahCount }
        val surahNames = surahs.associate { it.index to it.name }

        val dueCards = hifzDao.dueCards(today)
        val upcomingCards = hifzDao.upcomingCards(today, EXTRA_REVIEW_POOL)

        val newVerses = hifzDao.planOnce()?.let { plan ->
            val cursor = QuranCursor(plan.cursorSurah, plan.cursorAyah)
            val assignment = DailyPlanBuilder.assignmentFor(cursor, plan.versesPerDay, ayahCounts)
            assignment?.let { portion ->
                (portion.fromAyah..portion.toAyah)
                    .filter { ayah -> hifzDao.card(portion.surah, ayah) == null }
                    .map { ayah -> SessionVerse(portion.surah, ayah) }
            } ?: emptyList()
        } ?: emptyList()

        val plan = SessionBuilder.build(
            minutes = minutes,
            candidates = SessionBuilder.Candidates(
                overdue = dueCards.map { SessionVerse(it.surah, it.ayah) },
                newVerses = newVerses,
                extra = upcomingCards.map { SessionVerse(it.surah, it.ayah) },
            ),
        )

        val cardsByVerse = (dueCards + upcomingCards).associateBy { it.surah to it.ayah }
        val items = plan.items.mapNotNull { item ->
            val ayah = quranDao.ayah(item.surah, item.ayah) ?: return@mapNotNull null
            val card = cardsByVerse[item.surah to item.ayah]
            SessionItemView(
                kind = item.kind,
                surah = item.surah,
                surahName = surahNames[item.surah] ?: ArabicDigits.toArabic(item.surah),
                ayah = item.ayah,
                text = ayah.text,
                estimatedSeconds = item.estimatedSeconds,
                repetitions = card?.repetitions ?: 0,
                intervalDays = card?.intervalDays ?: 0,
            )
        }
        return TimeBudgetSession(plan = plan, items = items)
    }

    /** تقييم آية بموقعها، للجلسات التي تعرف السورة والآية فقط. */
    suspend fun gradeVerse(surah: Int, ayah: Int, grade: ReviewGrade): SrsCard? =
        grade(0L, surah, ayah, grade)

    /**
     * يحفظ آية جديدة من داخل جلسة محدودة الوقت: ينشئ بطاقتها (استحقاق غداً) بنفس جدول SM-2،
     * ويسجّل الحفظ في نشاط اليوم ليُحتسب في الإحصائيات، ويقدّم مؤشر الخطة بعد الآية.
     * يعيد true إذا كانت الآية جديدة فعلاً.
     */
    suspend fun memorizeAyah(surah: Int, ayah: Int): Boolean {
        val today = today()
        val now = System.currentTimeMillis()
        val existing = hifzDao.card(surah, ayah)
        if (existing == null) {
            val id = hifzDao.insertCard(
                ReviewCardEntity(
                    surah = surah,
                    ayah = ayah,
                    easeFactor = Sm2Scheduler.DEFAULT_EASE,
                    intervalDays = 0,
                    repetitions = 0,
                    lapses = 0,
                    dueEpochDay = today + Sm2Scheduler.FIRST_INTERVAL_DAYS,
                    lastReviewedEpochDay = null,
                    createdAt = now,
                )
            )
            if (id > 0) {
                hifzDao.insertLog(
                    ReviewLogEntity(
                        cardId = id,
                        surah = surah,
                        ayah = ayah,
                        grade = MEMORIZED_GRADE,
                        reviewedAtEpochDay = today,
                        reviewedAtMillis = now,
                        previousInterval = 0,
                        newInterval = Sm2Scheduler.FIRST_INTERVAL_DAYS,
                    )
                )
            }
        }
        advanceCursorPast(surah, ayah)
        return existing == null
    }

    /** يقدّم مؤشر الخطة إلى ما بعد الآية المحفوظة، ولا يرجعه للخلف أبداً. */
    private suspend fun advanceCursorPast(surah: Int, ayah: Int) {
        val plan = hifzDao.planOnce() ?: return
        if (surah < plan.cursorSurah) return
        if (surah == plan.cursorSurah && ayah < plan.cursorAyah) return
        val ayahCount = quranDao.surahsOnce().firstOrNull { it.index == surah }?.ayahCount ?: return
        val next = if (ayah >= ayahCount) {
            QuranCursor(surah = surah + 1, ayah = 1)
        } else {
            QuranCursor(surah = surah, ayah = ayah + 1)
        }
        hifzDao.savePlan(
            plan.copy(
                cursorSurah = next.surah,
                cursorAyah = next.ayah,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    fun stats(): Flow<HifzStats> {
        val today = today()
        return combine(
            hifzDao.reviewDays(),
            hifzDao.intervals(),
            hifzDao.dueCount(today),
            hifzDao.reviewsOn(today),
        ) { days, intervals, due, reviewsToday ->
            HifzStats(
                streakDays = StatsCalculator.streakDays(days, today),
                memorizedVerses = intervals.size,
                masteryPercent = StatsCalculator.masteryPercent(intervals, Sm2Scheduler.MASTERED_INTERVAL_DAYS),
                dueToday = due,
                reviewsToday = reviewsToday,
                activity = StatsCalculator.lastDaysActivity(days, today, 7),
            )
        }
    }

    /** للعامل الذي يرسل التذكير: هل هناك ما يستحق التنبيه اليوم؟ */
    suspend fun reminderContent(): Pair<Int, DailyAssignment?> {
        val today = today()
        val due = hifzDao.dueCountOnce(today)
        val plan = hifzDao.planOnce()
        val assignment = if (plan == null) {
            null
        } else {
            val counts = quranDao.surahsOnce().associate { it.index to it.ayahCount }
            DailyPlanBuilder.assignmentFor(
                QuranCursor(plan.cursorSurah, plan.cursorAyah),
                plan.versesPerDay,
                counts,
            )
        }
        return due to assignment
    }
}
