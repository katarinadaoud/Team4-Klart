package no.uio.ifi.in2000.team4.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.LanguagePreference
import no.uio.ifi.in2000.team4.core.model.TemperatureUnit
import no.uio.ifi.in2000.team4.core.model.ThemePreference
import no.uio.ifi.in2000.team4.core.model.UserPreferences
import no.uio.ifi.in2000.team4.data.preferences.UserPreferencesRepository
import javax.inject.Inject

@HiltViewModel
class ProfileScreenViewModel @Inject constructor(
    private val repository: UserPreferencesRepository,
) : ViewModel() {
    val preferences = repository.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences.DEFAULT,
    )

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { repository.setTheme(theme) }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { repository.setTemperatureUnit(unit) }
    }

    fun setLanguage(language: LanguagePreference) {
        viewModelScope.launch { repository.setLanguage(language.tag) }
    }
}
