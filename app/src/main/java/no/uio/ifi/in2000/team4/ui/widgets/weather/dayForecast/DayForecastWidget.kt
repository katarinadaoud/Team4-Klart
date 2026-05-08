package no.uio.ifi.in2000.team4.ui.widgets.weather.dayForecast

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame

/**
 * Reference widget. Copy this shape when adding new widgets:
 *   - **Stateful entry** ([DayForecastWidget]) — gets the ViewModel via
 *     `hiltViewModelScoped(key)`, propagates inputs to the VM through a
 *     single `LaunchedEffect`, wraps content in [WidgetFrame].
 *   - **Stateless content** ([DayForecastWidgetContent]) — takes a UiState
 *     and renders. Preview-friendly, easy to test.
 *
 * The split between stateful and stateless is intentional — keep it in copies.
 */
@Composable
fun DayForecastWidget(
    modifier: Modifier = Modifier,
    key: String,
    location: Coordinates,
) {
    val viewModel: DayForecastViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(location) {
        viewModel.updateLocation(location)
    }

    WidgetFrame(modifier = modifier) {
        DayForecastWidgetContent(uiState = uiState)
    }
}

@Composable
fun DayForecastWidgetContent(
    uiState: DayForecastUiState,
    modifier: Modifier = Modifier,
) {
    when (val result = uiState.nowcast) {
        is QueryState.Loading -> {
            Text(text = stringResource(R.string.state_loading), modifier = modifier)
        }

        is QueryState.Error -> Text(
            text = stringResource(R.string.error_with_message, result.exception.message ?: ""),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier,
        )

        is QueryState.Success -> {
            val temp = result.data?.currentCondition?.airTemperature?.amount
            Text(
                text = temp?.let { "${it}°C" } ?: "—",
                modifier = modifier,
            )
        }
    }
}
