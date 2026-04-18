package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.repository.DayTextForecastRepository
import org.maplibre.android.geometry.LatLng
import java.time.Instant

data class TextForecastUiState(
    val location: LatLng = LatLng(0.0, 0.0),
    val referenceTime: Instant = Instant.now()
)

class TextForecastViewModel : ViewModel() {
    private val repository = DayTextForecastRepository()
    private val _uiState = MutableStateFlow(TextForecastUiState())
    val uiState = _uiState.asStateFlow()

    val forecastQuery = Query(
        function = {
            repository.getForecastForNext24Hours(
                _uiState.value.location,
                _uiState.value.referenceTime
            )
        },
        scope = viewModelScope
    )

    fun updateParams(location: LatLng, time: Instant) {
        _uiState.update { it.copy(location = location, referenceTime = time) }
        forecastQuery.refetch()
    }
}

class TextForecastWidget : Widget {
    override val name = "Weather Summary"
    override val id = "text.forecast.daily"
    override val size = WidgetSize.TwoByOne

    @Composable
    override fun Content(modifier: Modifier, location: LatLng, referenceTime: Instant) {
        val viewModel: TextForecastViewModel = viewModel(key = id)
        val forecastState by viewModel.forecastQuery.state.collectAsStateWithLifecycle()

        LaunchedEffect(location, referenceTime) {
            viewModel.updateParams(location, referenceTime)
        }

        Column(modifier = modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.text_forecast_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            when (val state = forecastState) {
                is QueryState.Loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                is QueryState.Error -> Text("Could not load forecast text.")
                is QueryState.Success -> {
                    if (state.data.isEmpty()) {
                        Text("No detailed forecast available for this area.")
                    } else {
                        state.data.forEach { forecast ->
                            Text(
                                text = forecast.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = forecast.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}