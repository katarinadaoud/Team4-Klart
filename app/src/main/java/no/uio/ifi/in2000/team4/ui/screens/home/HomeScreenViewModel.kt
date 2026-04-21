package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataBundle
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng
import javax.inject.Inject

/**
 * This class is work in progress by @author (anderfm)
 * At the moment all data from repositories are fetched at the same time,
 *      potential problem with widget not loading at the same time/waiting for slower apis.
 * Priority has been to get the pipeline from datasource to UI working.
 * @author will deal with this later.
 *
 * Regarding Query:
 * Query is probably best suited for VM -> Repository data fetching,
 * and not ideally suited for UiState.
 */

data class HomeScreenData(
    val location: LatLng = LatLng(OSLO),
    val weatherData: WeatherDataBundle, // For weather widgets
    // UV widgets
    // Alerts
)

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val data: HomeScreenData,
        val isRefreshing: Boolean = false
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private var currentLocation: LatLng = LatLng(OSLO)

    private val weatherQuery = Query(
        function = { weatherRepository.getWeatherData(currentLocation) },
        scope = viewModelScope
    )

//    private val uvQuery = Query(
//        function = { uvRepository.getUvForecast(currentLocation) },
//        scope = viewModelScope
//    )

    val uiState: StateFlow<HomeUiState> = combine(
        weatherQuery.state,
        weatherQuery.isFetching,
//        uvQuery.state,
//        uvQuery.isFetching
    ) { weatherState, weatherFetching /*, uvState, uvFetching */ ->
        val isRefreshing = weatherFetching /* || uvFetching */

        when {
            weatherState is QueryState.Error ->
                HomeUiState.Error("Unable to load weather data")
//            uvState is QueryState.Error ->
//                HomeUiState.Error("Unable to load UV data")
            weatherState is QueryState.Success /* && uvState is QueryState.Success */ ->
                HomeUiState.Success(
                    data = HomeScreenData(
                        location = currentLocation,
                        weatherData = weatherState.data,
//                        uvData = uvState.data
                    ),
                    isRefreshing = isRefreshing
                )

            else -> HomeUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState.Loading
    )


    fun refreshAll() {
        weatherQuery.refetch()
    }
}


/** Work in progress:
 * When adding new widgets to Home Screen:
 * - Add a repository dependency to the ViewModel constructor only when the
 *   required repository has not already been added.
 * - Update HomeData with the variables required by the widget.
 */




