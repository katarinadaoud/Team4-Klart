package no.uio.ifi.in2000.team4.ui.widgets.weather.uv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.uv.UvRepository
import no.uio.ifi.in2000.team4.data.uv.dtos.UvAlbedo
import no.uio.ifi.in2000.team4.data.uv.dtos.UvOctal
import no.uio.ifi.in2000.team4.data.uv.models.UvMeasurement
import no.uio.ifi.in2000.team4.data.uv.toUvAlbedo
import no.uio.ifi.in2000.team4.data.uv.toUvOctal
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import javax.inject.Inject

data class UvWidgetUiState(
    val query: QueryState<UvMeasurement?> = QueryState.Loading,
)

private data class UvInputs(
    val coordinates: Coordinates,
    val octal: UvOctal,
    val albedo: UvAlbedo,
)

@HiltViewModel
class UvWidgetViewModel @Inject constructor(
    private val uvRepository: UvRepository,
    locationRepository: LocationRepository,
    forecastRepository: ForecastRepository,
) : ViewModel() {
    private val inputs = MutableStateFlow<UvInputs?>(null)

    private val uvQuery: Query<UvMeasurement?> = Query(
        function = {
            val current = inputs.value ?: return@Query null
            uvRepository.getUvForecast(
                coordinates = current.coordinates,
                octal = current.octal,
                albedo = current.albedo,
            )
        },
        scope = viewModelScope,
    )

    val uiState: StateFlow<UvWidgetUiState> = uvQuery.state
        .map { UvWidgetUiState(query = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UvWidgetUiState())

    init {
        val symbolFlow = forecastRepository.forecastFlow
            .map { state ->
                (state as? QueryState.Success)?.data
                    ?.timeStep?.firstOrNull()
                    ?.let { it.next1Hour ?: it.next6Hour }
                    ?.symbolCode
                    ?: WeatherSymbolCode.UNKNOWN
            }

        combine(
            locationRepository.locationFlow.map { it.coordinates },
            symbolFlow,
        ) { coordinates, symbol ->
            UvInputs(
                coordinates = coordinates,
                octal = symbol.toUvOctal(),
                albedo = symbol.toUvAlbedo(),
            )
        }
            .distinctUntilChanged()
            .onEach { next ->
                inputs.value = next
                uvQuery.refetch()
            }
            .launchIn(viewModelScope)
    }
}
