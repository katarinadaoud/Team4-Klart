package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode
import no.uio.ifi.in2000.team4.data.alerts.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import javax.inject.Inject

@HiltViewModel
class AlertsScreenViewModel @Inject constructor(
    private val alertsRepository: AlertsRepository
) : ViewModel() {

    private val _selectedCountry = MutableStateFlow(CountryCode.ALL)
    val selectedCountry: StateFlow<CountryCode> = _selectedCountry.asStateFlow()

    val data: Query<List<WeatherAlert>> =
        Query(function = { alertsRepository.getAlerts().alerts }, viewModelScope)

    val filteredAlerts =
        combine(
            data.state,
            _selectedCountry
        ) { state: QueryState<List<WeatherAlert>>, country: CountryCode ->
            when (state) {
                is QueryState.Success -> {
                    val filtered = if (country == CountryCode.ALL) state.data
                    else state.data.filter {
                        it.countryCode.equals(
                            country.code,
                            ignoreCase = true
                        )
                    }
                    QueryState.Success(filtered)
                }

                is QueryState.Error -> state
                is QueryState.Loading -> state
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QueryState.Loading)

    fun selectCountry(country: CountryCode) {
        _selectedCountry.value = country
    }
}