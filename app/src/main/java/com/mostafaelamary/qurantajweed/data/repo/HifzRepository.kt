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
