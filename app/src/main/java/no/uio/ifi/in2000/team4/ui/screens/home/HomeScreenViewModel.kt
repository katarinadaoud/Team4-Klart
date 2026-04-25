package no.uio.ifi.in2000.team4.ui.screens.home

import android.util.Log
import androidx.annotation.Nullable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.location.SelectedLocation
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataBundle
import no.uio.ifi.in2000.team4.data.weather.repository.NowcastRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.components.widgetCards.WidgetInfo
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng
import javax.inject.Inject

/**
 * This class is work in progress by @author (anderfm)
 * The ViewModel acts as an orchestrator between the UI and repositories.
 *
 * At the moment all data from repositories are fetched at the same time,
 *      potential problem with widget not loading at the same time/waiting for slower apis.
 * Priority has been to get the pipeline from datasource to UI working.
 * @author will deal with this later.
 *
 * Regarding Query:
 * Query is probably best suited for VM -> Repository data fetching,
 * and not ideally suited for UiState.
 */

/** Work in progress:
 * When adding new widgets to Home Screen:
 * - Add a repository dependency to the ViewModel constructor only when the
 *   required repository has not already been added.
 * - Update HomeData with the variables required by the widget.
 * - To be continued...
 */

data class HomeScreenData(
    val location: SelectedLocation,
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
    private val weatherRepository: WeatherRepository,
    private val nowcastRepository: NowcastRepository
) : ViewModel() {

    private var selectedLocation: SelectedLocation = SelectedLocation.DEFAULT

    // val widgetRekkefølge // state // List

    private val weatherQuery = Query(
        function = { nowcastRepository.getWeather(selectedLocation.coordinates) },
        scope = viewModelScope
    )

    /* Example of how new repository is added */
//    private val uvQuery = Query(
//        function = { uvRepository.getUvForecast(selectedLocation) },
//        scope = viewModelScope
//    )

    /* WiP(uiState): All data is bundled in 1 UiState.
    Alternatively, a separate UiState can be created per data source (e.g., MET, NILU, NAAF, etc.).
    There are strong reasons to define a separate UiState per data source,
    both to improve data loading within widgets and to avoid creating an overly large and complex UI state producer.
    */

    val uiState: StateFlow<HomeUiState> = combine(
        weatherQuery.state,
        weatherQuery.isFetching,
//        uvQuery.state,
//        uvQuery.isFetching
    ) { weatherState, weatherFetching /*, uvState, uvFetching */ ->
        val isRefreshing = weatherFetching /* || uvFetching */

        when {
            weatherState is QueryState.Error -> {
                // Her skriver vi ut feilen i konsollen slik at vi kan finne den:
                Log.d("QueryError)",  "${weatherState.exception}")
                HomeUiState.Error("Unable to load weather data")
            }
//            uvState is QueryState.Error ->
//                HomeUiState.Error("Unable to load UV data")
            weatherState is QueryState.Success /* && uvState is QueryState.Success */ ->
                HomeUiState.Success(
                    data = HomeScreenData(
                        location = selectedLocation,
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

    /* --- Drawer state --- */

    private val _drawerState = MutableStateFlow<WidgetInfo?>(null)
    val drawerState: StateFlow<WidgetInfo?> = _drawerState.asStateFlow()

    fun showDrawer(widget: WidgetInfo) {
        _drawerState.value = widget
    }

    fun dismissDrawer() {
        _drawerState.value = null
    }


    fun refreshAll() {
        weatherQuery.refetch()
    }

}







