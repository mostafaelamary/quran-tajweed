package com.mostafaelamary.qurantajweed.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.data.local.QuranSeeder
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.data.repo.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val repository: QuranRepository,
    private val seeder: QuranSeeder,
) : ViewModel() {

    val reciters: List<Reciter> = ReciterCatalog.ALL

    /** نص حقيقي من المصحف لمعاينة حجم الخط (الآية ١:١ كما وردت في المصدر). */
    private val sample = MutableStateFlow<String?>(null)
    val sampleText: StateFlow<String?> = sample.asStateFlow()

    init {
        viewModelScope.launch {
            seeder.seedIfNeeded()
            sample.value = repository.ayah(1, 1)?.text
        }
    }

    val settings: StateFlow<UserSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings(),
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setFontSize(sp: Int) {
        viewModelScope.launch { settingsRepository.setFontSize(sp) }
    }

    fun setReciter(id: String) {
        viewModelScope.launch { settingsRepository.setReciter(id) }
    }
}
