package com.mostafaelamary.qurantajweed.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val query: String = "",
    val results: List<Ayah> = emptyList(),
    val loading: Boolean = false,
    val searched: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: QuranRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    val query: StateFlow<String> = queryFlow.asStateFlow()

    val state: StateFlow<SearchUiState> = queryFlow.flatMapLatest { raw ->
        flow {
            val trimmed = raw.trim()
            if (trimmed.length < MIN_QUERY_LENGTH) {
                emit(SearchUiState(query = raw))
                return@flow
            }
            emit(SearchUiState(query = raw, loading = true))
            delay(DEBOUNCE_MS)
            emit(
                SearchUiState(
                    query = raw,
                    results = repository.search(trimmed),
                    loading = false,
                    searched = true,
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(value: String) {
        queryFlow.value = value
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
        const val DEBOUNCE_MS = 250L
    }
}
