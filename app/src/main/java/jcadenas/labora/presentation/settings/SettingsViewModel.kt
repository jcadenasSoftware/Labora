package jcadenas.labora.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import jcadenas.labora.data.settings.SettingsRepository
import jcadenas.labora.data.settings.SettingsRepositoryImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settings: SettingsRepository) : ViewModel() {
    val legalWeeklyHours: StateFlow<Double> = settings.legalWeeklyHoursFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 44.0)

    fun setLegalWeeklyHours(value: Double) {
        viewModelScope.launch {
            settings.setLegalWeeklyHours(value)
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repo = SettingsRepositoryImpl(context)
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repo) as T
        }
    }
}
