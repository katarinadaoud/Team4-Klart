package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// --- PURE UI MODEL ---
data class SunEventsModel(
    val sunrise: String,
    val sunset: String
)

data class SunUiState(
    val location: Coordinates = Coordinates(0.0, 0.0),
    val referenceTime: Instant = Instant.now()
)

// --- VIEWMODEL ---
@HiltViewModel
class SunUpAndDownViewModel @Inject constructor(
    private val sunpositionRepository: SunpositionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SunUiState())
    val uiState = _uiState.asStateFlow()

    private val sunMovementQuery = Query(
        function = { sunpositionRepository.getSunMovement(_uiState.value.location) },
        scope = viewModelScope
    )

    // Formats raw domain strings into the pure UI SunEventsModel
    val sunEventsState = combine(
        sunMovementQuery.state,
        _uiState
    ) { queryState, state ->
        when (queryState) {
            is QueryState.Success -> {
                val data = queryState.data
                val localZone = ZoneId.systemDefault()
                val today = state.referenceTime.atZone(localZone).toLocalDate()

                val sunriseStr = data.sunriseTimes.find { isSameDay(it, today, localZone) }
                val sunsetStr = data.sunsetTimes.find { isSameDay(it, today, localZone) }

                QueryState.Success(
                    SunEventsModel(
                        sunrise = sunriseStr?.let { formatTime(it, localZone) } ?: "--:--",
                        sunset = sunsetStr?.let { formatTime(it, localZone) } ?: "--:--"
                    )
                )
            }

            is QueryState.Loading -> QueryState.Loading
            is QueryState.Error -> QueryState.Error(queryState.exception)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QueryState.Loading)

    // The single, race-condition-free update function
    fun updateParams(newLocation: Coordinates, newTime: Instant) {
        val current = _uiState.value
        if (current.location != newLocation || current.referenceTime != newTime) {
            _uiState.update { it.copy(location = newLocation, referenceTime = newTime) }
            sunMovementQuery.refetch()
        }
    }

    private fun isSameDay(isoString: String, today: LocalDate, zone: ZoneId): Boolean {
        return try {
            OffsetDateTime.parse(isoString).atZoneSameInstant(zone).toLocalDate() == today
        } catch (e: Exception) {
            false
        }
    }

    private fun formatTime(isoString: String, zone: ZoneId): String {
        return try {
            OffsetDateTime.parse(isoString)
                .atZoneSameInstant(zone)
                .format(DateTimeFormatter.ofPattern("HH:mm"))
        } catch (e: Exception) {
            "--:--"
        }
    }
}