package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.core.model.Coordinates
import java.time.Instant
import java.time.ZoneId


data class DemoUiState(
    val referenceTime: Instant = Instant.now(),
    val location: Coordinates = Coordinates(0.0, 0.0),
    val place: QueryState<Place?> = QueryState.Loading
)

class FixedWidgetViewModel : ViewModel() {
    private val locationRepository = LocationRepository()

    private val _uiState = MutableStateFlow(DemoUiState())
    val uiState = _uiState.asStateFlow()

    val place = Query(
        function = { locationRepository.reverseGeocode(_uiState.value.location) },
        viewModelScope
    )

    init {
        viewModelScope.launch {
            place.state.collect { queryState ->
                _uiState.update { it.copy(place = queryState) }
            }
        }
    }

    fun updateLocation(location: Coordinates) {
        _uiState.update { it.copy(location = location) }
        place.refetch()
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
    }
}

class FixedWidget : Widget {
    override val name = "Fixed"
    override val id = "fixed"
    override val size = WidgetSize.TwoByTwo

    @Composable
    override fun Content(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant
    ) {
        View(modifier, location, referenceTime)
    }

    @Composable
    private fun View(
        modifier: Modifier,
        location: Coordinates,
        referenceTime: Instant,
        viewModel: FixedWidgetViewModel = viewModel()
    ) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(location) {
            viewModel.updateLocation(location)
        }

        LaunchedEffect(referenceTime) {
            viewModel.updateReferenceTime(referenceTime)
        }

        val local = referenceTime.atZone(ZoneId.systemDefault())

        Box(modifier = modifier.padding(16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlaceLine(
                    placeState = uiState.place,
                    fallbackLocation = location,
                )
                Text(
                    text = "%02d:%02d".format(local.hour, local.minute),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${local.dayOfMonth}. ${
                        local.month.name.lowercase().replaceFirstChar { it.uppercase() }
                    } ${local.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    @Composable
    private fun PlaceLine(
        placeState: QueryState<Place?>,
        fallbackLocation: Coordinates
    ) {
        val placeName = when (placeState) {
            is QueryState.Success -> placeState.data?.let { place ->
                place.city
                    ?: place.district
                    ?: place.locality
                    ?: place.name
            }
            else -> null
        }

        Text(
            text = placeName ?: "%.4f°N, %.4f°E".format(
                fallbackLocation.latitude,
                fallbackLocation.longitude
            ),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }

    override fun detail(location: Coordinates, referenceTime: Instant): DetailConfig {
        val local = referenceTime.atZone(ZoneId.systemDefault())

        return DetailConfig.Drawer(
            onDismiss = { },
            content = { modifier ->
                Column(
                    modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "%02d:%02d".format(local.hour, local.minute),
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "${local.dayOfMonth}. ${
                            local.month.name.lowercase().replaceFirstChar { it.uppercase() }
                        } ${local.year}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(R.string.label_latitude, location.latitude),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.label_longitude, location.longitude),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        )
    }
}