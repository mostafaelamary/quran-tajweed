package com.mostafaelamary.qurantajweed.ui.salawat

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SalawatUiState(val count: Int = 0, val todayCount: Int = 0)

/** عدّاد الصلاة على النبي ﷺ، محفوظ على الجهاز. */
@HiltViewModel
class SalawatViewModel @Inject constructor(
    @ApplicationContext context: Context,
) : ViewModel() {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<SalawatUiState> = _state.asStateFlow()

    fun increment() {
        val total = prefs.getInt(KEY_TOTAL, 0) + 1
        val day = prefs.getInt(KEY_DAY, 0) + 1
        prefs.edit().putInt(KEY_TOTAL, total).putInt(KEY_DAY, day).apply()
        _state.value = SalawatUiState(count = total, todayCount = day)
    }

    fun resetToday() {
        prefs.edit().putInt(KEY_DAY, 0).apply()
        _state.value = _state.value.copy(todayCount = 0)
    }

    private fun load(): SalawatUiState =
        SalawatUiState(prefs.getInt(KEY_TOTAL, 0), prefs.getInt(KEY_DAY, 0))

    companion object {
        const val PREFS = "salawat"
        const val KEY_TOTAL = "total"
        const val KEY_DAY = "today"
    }
}
