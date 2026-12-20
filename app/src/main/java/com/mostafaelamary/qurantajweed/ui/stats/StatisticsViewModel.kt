package com.mostafaelamary.qurantajweed.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.data.repo.HifzStats
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    repository: HifzRepository,
) : ViewModel() {

    val stats: StateFlow<HifzStats> = repository.stats().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HifzStats(),
    )
}
