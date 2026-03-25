package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode
import no.uio.ifi.in2000.team4.data.query.Query
class AlertsScreenViewModel : ViewModel() {
    private val alertsRepository = AlertsRepository()

    private val _selectedCountry = MutableStateFlow(CountryCode.NORWAY)
    val selectedCountry: StateFlow<CountryCode> = _selectedCountry.asStateFlow()

    val data = Query(function = { alertsRepository.getAlerts(selectedCountry.value) }, viewModelScope)

    fun selectCountry(country: CountryCode) {
        _selectedCountry.value = country
    }
}