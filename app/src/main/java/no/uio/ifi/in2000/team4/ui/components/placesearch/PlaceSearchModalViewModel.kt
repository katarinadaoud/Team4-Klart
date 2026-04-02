package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepositoryInterface
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState

data class PlaceSearchState(
    val term: String = "",
    val isFetching: Boolean = false,
    val results: QueryState<List<Place>> = QueryState.Loading
)

class PlaceSearchModalViewModel(
    private val locationRepository: LocationRepositoryInterface = LocationRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(PlaceSearchState())
    val state: StateFlow<PlaceSearchState> = _state.asStateFlow()

    private val results = Query(
        function = {
            val term = _state.value.term

            if (term.isEmpty()) {
                return@Query emptyList()
            }

            locationRepository.searchLocations(term)
        },
        viewModelScope
    )

    init {
        viewModelScope.launch {
            combine(results.state, results.isFetching) { queryState, isFetching ->
                _state.value.copy(results = queryState, isFetching = isFetching)
            }.collect { _state.value = it }
        }
    }

    fun updateTerm(term: String) {
        _state.value = _state.value.copy(term = term)
        results.refetch()
    }

    fun reset() {
        _state.update { PlaceSearchState() }
    }
}