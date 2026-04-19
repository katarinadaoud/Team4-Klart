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
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.repository.DayTextForecastRepository
import org.maplibre.android.geometry.LatLng
import java.time.Instant

// --- PURE UI MODEL ---
data class TextForecastUiModel(
    val title: String,
    val text: String
)

data class TextForecastUiState(
    val location: LatLng = LatLng(0.0, 0.0),
    val referenceTime: Instant = Instant.now()
)

// --- VIEWMODEL ---
class TextForecastViewModel : ViewModel() {
    private val repository = DayTextForecastRepository()

    private val _uiState = MutableStateFlow(TextForecastUiState())
    val uiState = _uiState.asStateFlow()

    private val forecastQuery = Query(
        function = {
            repository.getForecastForNext24Hours(
                _uiState.value.location,
                _uiState.value.referenceTime
            )
        },
        scope = viewModelScope
    )

    // Maps the Domain model strictly to our UI Model
    val forecastState: StateFlow<QueryState<List<TextForecastUiModel>>> = combine(
        forecastQuery.state,
        _uiState
    ) { queryState, _ ->
        when (queryState) {
            is QueryState.Success -> {
                val mapped = queryState.data.map {
                    TextForecastUiModel(
                        title = it.title,
                        text = it.text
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
        initialValue = QueryState.Loading as QueryState<List<TextForecastUiModel>>
    )

    // Single race-condition-free update function
    fun updateParams(newLocation: LatLng, newTime: Instant) {
        val current = _uiState.value
        if (current.location != newLocation || current.referenceTime != newTime) {
            _uiState.update { it.copy(location = newLocation, referenceTime = newTime) }
            forecastQuery.refetch()
        }
    }
}