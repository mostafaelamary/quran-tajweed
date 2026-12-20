package com.mostafaelamary.qurantajweed.ui.surah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.local.QuranSeeder
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import com.mostafaelamary.qurantajweed.domain.model.JuzInfo
import com.mostafaelamary.qurantajweed.domain.model.Surah
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SurahListUiState(
    val surahs: List<Surah> = emptyList(),
    val juzs: List<JuzInfo> = emptyList(),
    val selectedTab: Int = 0,
    val loading: Boolean = true,
) {
    val totalAyahs: Int get() = surahs.sumOf { it.ayahCount }
}

@HiltViewModel
class SurahListViewModel @Inject constructor(
    repository: QuranRepository,
    private val seeder: QuranSeeder,
) : ViewModel() {

    private val selectedTab = MutableStateFlow(0)

    val state: StateFlow<SurahListUiState> =
        combine(repository.surahs(), repository.juzList(), selectedTab) { surahs, juzs, tab ->
            SurahListUiState(
                surahs = surahs,
                juzs = juzs,
                selectedTab = tab,
                loading = surahs.isEmpty(),
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SurahListUiState(),
        )

    init {
        viewModelScope.launch(Dispatchers.IO) { seeder.seedIfNeeded() }
    }

    fun selectTab(index: Int) {
        selectedTab.value = index
    }
}
