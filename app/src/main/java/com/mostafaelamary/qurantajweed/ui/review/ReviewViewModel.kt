package com.mostafaelamary.qurantajweed.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.data.repo.ReviewItem
import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewUiState(
    val items: List<ReviewItem> = emptyList(),
    val index: Int = 0,
    val revealed: Boolean = false,
    val loading: Boolean = true,
    val finished: Boolean = false,
    val reviewedCount: Int = 0,
    val nextIntervalDays: Int = 0,
) {
    val current: ReviewItem? get() = items.getOrNull(index)
    val total: Int get() = items.size
    val position: Int get() = (index + 1).coerceAtMost(items.size.coerceAtLeast(1))
}

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val repository: HifzRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val items = repository.dueItems()
            _state.value = ReviewUiState(
                items = items,
                loading = false,
                finished = items.isEmpty(),
            )
        }
    }

    fun reveal() {
        _state.value = _state.value.copy(revealed = true)
    }

    fun grade(grade: ReviewGrade) {
        val current = _state.value.current ?: return
        viewModelScope.launch {
            val updated = repository.grade(current.cardId, current.surah, current.ayah, grade)
            val nextIndex = _state.value.index + 1
            val finished = nextIndex >= _state.value.items.size
            _state.value = _state.value.copy(
                index = nextIndex,
                revealed = false,
                reviewedCount = _state.value.reviewedCount + 1,
                finished = finished,
                nextIntervalDays = updated?.intervalDays ?: 0,
            )
        }
    }
}
