package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCodes
import no.uio.ifi.in2000.team4.data.alerts.models.WeatherAlert
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState

class AlertsScreenViewModel : ViewModel() {
    private val alertsRepository = AlertsRepository()

    val data = Query(function = { alertsRepository.getAlerts(CountryCodes.NORWAY) }, viewModelScope)
}