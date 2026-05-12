package no.uio.ifi.in2000.team4.data.weather.useCase

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepositoryInterface
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import javax.inject.Inject

data class LocationDetail(
    val place: QueryState<Place?>,
    val nowcast: QueryState<Nowcast>,
)

class GetLocationDetailUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val geocodingRepository: LocationRepositoryInterface,
) {
    operator fun invoke(coordinates: Coordinates, scope: CoroutineScope): StateFlow<LocationDetail> {
        val nowcastQuery = Query(
            function = {
                when (val result = forecastRepository.getMapMarkerNowcast(coordinates)) {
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

        return combine(nowcastQuery.state, placeQuery.state) { nowcastState, placeState ->
            LocationDetail(place = placeState, nowcast = nowcastState)
        }.stateIn(
            scope,
            SharingStarted.Eagerly,
            LocationDetail(place = QueryState.Loading, nowcast = QueryState.Loading),
        )
    }
}
