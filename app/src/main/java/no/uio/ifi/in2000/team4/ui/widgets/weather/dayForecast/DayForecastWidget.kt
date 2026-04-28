package no.uio.ifi.in2000.team4.ui.widgets.weather.dayForecast

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.core.model.Coordinates
import java.time.Instant

@Composable
fun DayForecastWidget(
    modifier: Modifier = Modifier,
    key: String,
    location: Coordinates,
    time: Instant
) {
    val viewModel: DayForecastViewModel = hiltViewModelScoped()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(key, location) {
        viewModel.updatetime(time)
        viewModel.updateLocation(location)
    }

    DayForecastWidgetContent(modifier, uiState.value)
}

@Composable
fun DayForecastWidgetContent(
    modifier: Modifier = Modifier,
    uiState: DayForecastUiState,
) {
    Text(modifier = modifier, text = uiState.toString())
}