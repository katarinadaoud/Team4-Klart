package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import java.time.Instant

// Pure UI Model
data class AlertUiModel(
    val id: String,
    val title: String,
    val levelCode: String,
    val levelColorHex: String,
    val typeColorHex: String,
    val areas: String,
    val rawAlert: WeatherAlert
)

data class AlertsWidgetUiState(
    val location: Coordinates = Coordinates(0.0, 0.0),
    val referenceTime: Instant = Instant.now()
)

class AlertsWidgetViewModel : ViewModel() {
    private val repository = AlertsRepository()

    private val _uiState = MutableStateFlow(AlertsWidgetUiState())
    val uiState = _uiState.asStateFlow()

    private val alertsQuery = Query(
        function = { repository.getAlertsForLocation(_uiState.value.location) },
        scope = viewModelScope
    )

    val widgetState: StateFlow<QueryState<List<AlertUiModel>>> = combine(
        alertsQuery.state,
        _uiState
    ) { queryState, _ ->
        when (queryState) {
            is QueryState.Success -> {
                val mapped = queryState.data.map { alert ->
                    AlertUiModel(
                        id = alert.identifier,
                        title = alert.title.short,
                        levelCode = alert.level.code.toString(),
                        levelColorHex = alert.level.color,
                        typeColorHex = alert.type.color,
                        areas = alert.areas.joinToString(", ") { it.name },
                        rawAlert = alert
                    )
                }
                QueryState.Success(mapped)
            }

            is QueryState.Loading -> QueryState.Loading
            is QueryState.Error -> QueryState.Error(queryState.exception)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QueryState.Loading as QueryState<List<AlertUiModel>>
    )

    fun updateParams(newLocation: Coordinates, newTime: Instant) {
        val current = _uiState.value
        if (current.location != newLocation || current.referenceTime != newTime) {
            _uiState.update { it.copy(location = newLocation, referenceTime = newTime) }
            alertsQuery.refetch()
        }
    }
}