import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import org.maplibre.android.geometry.LatLng
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class TodaySunEvents(
    val sunrise: String, // Pre-formatted (e.g., "05:52") or "--:--"
    val sunset: String
)

data class SunUiState(
    val location: LatLng = LatLng(0.0, 0.0),
    val referenceTime: Instant = Instant.now()
)

class SunUpAndDownViewModel : ViewModel() {
    private val sunpositionRepository = SunpositionRepository()

    private val _uiState = MutableStateFlow(SunUiState())
    val uiState = _uiState.asStateFlow()

    private val sunMovementQuery = Query(
        function = { sunpositionRepository.getSunMovement(_uiState.value.location) },
        scope = viewModelScope
    )

    // Combine the QueryState and the ReferenceTime to output pure UI data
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
                    TodaySunEvents(
                        sunrise = sunriseStr?.let { formatTime(it, localZone) } ?: "--:--",
                        sunset = sunsetStr?.let { formatTime(it, localZone) } ?: "--:--"
                    )
                )
            }

            is QueryState.Loading -> QueryState.Loading
            is QueryState.Error -> QueryState.Error(queryState.exception)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QueryState.Loading)

    fun updateLocation(location: LatLng) {
        if (_uiState.value.location != location) {
            _uiState.update { it.copy(location = location) }
            sunMovementQuery.refetch()
        }
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
        sunMovementQuery.refetch()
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