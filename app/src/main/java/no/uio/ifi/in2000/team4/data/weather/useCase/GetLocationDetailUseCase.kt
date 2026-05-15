package no.uio.ifi.in2000.team4.data.weather.useCase

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.GeocodingRepositoryInterface
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.preferences.UserPreferencesRepository
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import javax.inject.Inject

data class LocationDetail(
    val place: QueryState<Place?>,
    val tenDay: QueryState<TenDayForecastResult>,
)

class GetLocationDetailUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val geocodingRepository: GeocodingRepositoryInterface,
    private val preferencesRepository: UserPreferencesRepository,
    private val getTenDayForecast: GetTenDayForecastUseCase,
) {
    operator fun invoke(coordinates: Coordinates, scope: CoroutineScope): StateFlow<LocationDetail> {
        val forecastQuery = Query(
            function = {
                when (val result = forecastRepository.getMapMarkerForecast(coordinates)) {
                    is QueryState.Success -> result.data
                    is QueryState.Error -> throw result.exception
                    is QueryState.Loading -> error("Unexpected loading state")
                }
            },
            scope = scope,
        )

        val placeQuery = Query(
            function = { geocodingRepository.reverseGeocode(coordinates) },
            scope = scope,
        )

        return combine(
            forecastQuery.state,
            placeQuery.state,
            preferencesRepository.preferencesFlow,
        ) { forecastState, placeState, prefs ->
            val tenDay: QueryState<TenDayForecastResult> = when (forecastState) {
                is QueryState.Success -> QueryState.Success(getTenDayForecast(forecastState.data, prefs))
                is QueryState.Error -> QueryState.Error(forecastState.exception)
                is QueryState.Loading -> QueryState.Loading
            }

            LocationDetail(place = placeState, tenDay = tenDay)
        }.stateIn(
            scope,
            SharingStarted.Eagerly,
            LocationDetail(
                place = QueryState.Loading,
                tenDay = QueryState.Loading,
            ),
        )
    }
}
