package no.uio.ifi.in2000.team4.ui.components.placesearch

import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState

data class PlaceSearchState(
    val term: String = "",
    val isFetching: Boolean = false,
    val results: QueryState<List<Place>> = QueryState.Loading
)