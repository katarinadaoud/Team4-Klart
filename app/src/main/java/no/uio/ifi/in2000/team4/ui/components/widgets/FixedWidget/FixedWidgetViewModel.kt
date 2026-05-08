package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject


data class FixedWidgetUiModel(
    val placeName: String,
    val timeString: String
)

data class FixedWidgetUiState(
    val location: Coordinates = Coordinates(0.0, 0.0),
    val referenceTime: Instant = Instant.now()
)


@HiltViewModel
class FixedWidgetViewModel @Inject constructor(
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FixedWidgetUiState())
    val uiState: StateFlow<FixedWidgetUiState> = _uiState.asStateFlow()


    private val placeQuery = Query(
        function = { locationRepository.reverseGeocode(_uiState.value.location) },
        scope = viewModelScope
    )


    val widgetState: StateFlow<QueryState<FixedWidgetUiModel>> = combine(
        placeQuery.state,
        _uiState
    ) { queryState, state ->
        when (queryState) {
            is QueryState.Success -> {
                val place = queryState.data


                val resolvedName = place?.let {
                    it.city ?: it.district ?: it.locality ?: it.name
                } ?: "Unknown Location"


                val localTime = state.referenceTime.atZone(ZoneId.systemDefault())
                val timeStr = "%02d:%02d".format(localTime.hour, localTime.minute)

                QueryState.Success(FixedWidgetUiModel(resolvedName, timeStr))
            }

            is QueryState.Loading -> QueryState.Loading
            is QueryState.Error -> QueryState.Error(queryState.exception)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QueryState.Loading as QueryState<FixedWidgetUiModel>
    )

    fun updateParams(newLocation: Coordinates, newTime: Instant) {
        val current = _uiState.value
        if (current.location != newLocation || current.referenceTime != newTime) {
            _uiState.update { it.copy(location = newLocation, referenceTime = newTime) }
            placeQuery.refetch()
        }
    }
}