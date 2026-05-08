package no.uio.ifi.in2000.team4.ui.widgets.weather.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import javax.inject.Inject

data class AlertsWidgetUiState(
    val location: Coordinates = OSLO,
    val alerts: List<WeatherAlert> = emptyList(),
    val query: QueryState<List<WeatherAlert>> = QueryState.Loading,
)

@HiltViewModel
class AlertsWidgetViewModel @Inject constructor(
    private val alertsRepository: AlertsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AlertsWidgetUiState())
    val uiState = _uiState.asStateFlow()

    private val alertsQuery = Query(
        function = { alertsRepository.getAlertsForLocation(_uiState.value.location) },
        scope = viewModelScope,
    )

    init {
        viewModelScope.launch {
            alertsQuery.state.collect { state ->
                _uiState.update {
                    it.copy(
                        query = state,
                        alerts = if (state is QueryState.Success) state.data else it.alerts,
                    )
                }
            }
        }
    }

    fun updateLocation(location: Coordinates) {
        if (_uiState.value.location == location) return
        _uiState.update { it.copy(location = location) }
        alertsQuery.refetch()
    }
}
