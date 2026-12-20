package com.mostafaelamary.qurantajweed.ui.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mostafaelamary.qurantajweed.BuildConfig
import com.mostafaelamary.qurantajweed.data.remote.UpdateChecker
import com.mostafaelamary.qurantajweed.data.remote.UpdateResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UpdateUiState(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val checking: Boolean = false,
    val latestVersion: String? = null,
    val hasUpdate: Boolean = false,
    val apkUrl: String? = null,
    val releaseUrl: String? = null,
    val error: String? = null,
)

@HiltViewModel
class AboutViewModel @Inject constructor(
    private val updateChecker: UpdateChecker,
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    fun checkForUpdates() {
        if (_state.value.checking) return
        _state.value = _state.value.copy(checking = true, error = null)
        viewModelScope.launch {
            when (val result = updateChecker.check(BuildConfig.VERSION_NAME)) {
                is UpdateResult.Success -> _state.value = _state.value.copy(
                    checking = false,
                    latestVersion = result.info.latestVersion,
                    hasUpdate = result.hasUpdate,
                    apkUrl = result.info.apkUrl,
                    releaseUrl = result.info.releaseUrl,
                )

                UpdateResult.Failure -> _state.value = _state.value.copy(
                    checking = false,
                    error = "تعذّر التحقق من التحديثات. تأكد من الاتصال بالإنترنت.",
                )
            }
        }
    }
}
