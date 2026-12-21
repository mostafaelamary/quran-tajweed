package com.mostafaelamary.qurantajweed.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.data.repo.SessionItemView
import com.mostafaelamary.qurantajweed.domain.session.SessionItemKind
import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SessionPhase { BUILDING, READY, RUNNING, FINISHED }

data class SessionUiState(
    val phase: SessionPhase = SessionPhase.BUILDING,
    val minutes: Int = 10,
    val items: List<SessionItemView> = emptyList(),
    val index: Int = 0,
    val revealed: Boolean = false,
    val budgetSeconds: Int = 0,
    val plannedSeconds: Int = 0,
    val reviewedCount: Int = 0,
    val memorizedCount: Int = 0,
    val extraReviewedCount: Int = 0,
) {
    val current: SessionItemView? get() = items.getOrNull(index)
    val total: Int get() = items.size
    val position: Int get() = (index + 1).coerceAtMost(total.coerceAtLeast(1))
    val isEmpty: Boolean get() = items.isEmpty()

    /** الوقت المقدّر لما تبقّى من عناصر الجلسة. */
    val remainingSeconds: Int get() = items.drop(index).sumOf { it.estimatedSeconds }

    fun countOf(kind: SessionItemKind): Int = items.count { it.kind == kind }

    val overdueCount: Int get() = countOf(SessionItemKind.OVERDUE_REVIEW)
    val newCount: Int get() = countOf(SessionItemKind.NEW_MEMORIZATION)
    val extraCount: Int get() = countOf(SessionItemKind.EXTRA_REVIEW)
    val finishedCount: Int get() = reviewedCount + memorizedCount + extraReviewedCount
}

/**
 * جلسة «عندي ١٠ دقايق»: يختار المستخدم الوقت، فتُبنى الجلسة من المستحق ثم الجديد ثم الإضافي،
 * وكل تقييم يمر بنفس مستودع SM-2 الذي تمر به شاشة المراجعة، فلا جدول ثانٍ ولا إحصائيات منفصلة.
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val repository: HifzRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private var loadedMinutes: Int? = null

    fun start(minutes: Int) {
        if (loadedMinutes == minutes) return
        load(minutes)
    }

    fun changeMinutes(minutes: Int) {
        if (loadedMinutes == minutes) return
        load(minutes)
    }

    private fun load(minutes: Int) {
        loadedMinutes = minutes
        _state.value = SessionUiState(phase = SessionPhase.BUILDING, minutes = minutes)
        viewModelScope.launch {
            val session = repository.buildTimeBudgetSession(minutes)
            _state.value = SessionUiState(
                phase = SessionPhase.READY,
                minutes = session.plan.minutes,
                items = session.items,
                budgetSeconds = session.plan.budgetSeconds,
                plannedSeconds = session.plan.estimatedSeconds,
            )
        }
    }

    fun begin() {
        val current = _state.value
        if (current.items.isEmpty()) return
        _state.value = current.copy(phase = SessionPhase.RUNNING, index = 0, revealed = false)
    }

    fun reveal() {
        _state.value = _state.value.copy(revealed = true)
    }

    /** تقييم عنصر مراجعة (مستحق أو إضافي): يمر عبر SM-2 ثم ينتقل للعنصر التالي. */
    fun grade(grade: ReviewGrade) {
        val current = _state.value
        val item = current.current ?: return
        if (item.kind == SessionItemKind.NEW_MEMORIZATION) return
        viewModelScope.launch {
            repository.gradeVerse(item.surah, item.ayah, grade)
            val overdue = current.reviewedCount + if (item.kind == SessionItemKind.OVERDUE_REVIEW) 1 else 0
            val extra = current.extraReviewedCount + if (item.kind == SessionItemKind.EXTRA_REVIEW) 1 else 0
            advance(current, overdueCount = overdue, extraCount = extra)
        }
    }

    /** إتمام حفظ آية جديدة: تُنشأ بطاقتها في نفس جدول SM-2 ويُسجَّل الحفظ في نشاط اليوم. */
    fun memorize() {
        val current = _state.value
        val item = current.current ?: return
        if (item.kind != SessionItemKind.NEW_MEMORIZATION) return
        viewModelScope.launch {
            repository.memorizeAyah(item.surah, item.ayah)
            advance(current, newCount = current.memorizedCount + 1)
        }
    }

    fun finishEarly() {
        _state.value = _state.value.copy(phase = SessionPhase.FINISHED)
    }

    private fun advance(
        from: SessionUiState,
        overdueCount: Int = from.reviewedCount,
        newCount: Int = from.memorizedCount,
        extraCount: Int = from.extraReviewedCount,
    ) {
        val nextIndex = from.index + 1
        val finished = nextIndex >= from.items.size
        _state.value = from.copy(
            phase = if (finished) SessionPhase.FINISHED else SessionPhase.RUNNING,
            index = nextIndex,
            revealed = false,
            reviewedCount = overdueCount,
            memorizedCount = newCount,
            extraReviewedCount = extraCount,
        )
    }
}
