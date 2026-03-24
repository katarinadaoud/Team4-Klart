package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCodes
import no.uio.ifi.in2000.team4.data.query.Query

class AlertsScreenViewModel : ViewModel() {
    private val alertsRepository = AlertsRepository()

    val data = Query(function = { alertsRepository.getAlerts(CountryCodes.NORWAY) }, viewModelScope)
}