package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.screens.home.components.WeatherCard
import no.uio.ifi.in2000.team4.ui.theme.Typography

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = viewModel()
) {
    val data by viewModel.data.state.collectAsStateWithLifecycle()
    val isFetching by viewModel.data.isFetching.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Weather", style = Typography.headlineLarge)

        when (val result = data) {
            is QueryState.Loading -> Text("Loading current weather")
            is QueryState.Error -> Text(
                "Error: ${result.exception.message}",
                color = MaterialTheme.colorScheme.error
            )

            is QueryState.Success -> {
                if (isFetching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (result.data != null) {
                    WeatherCard(modifier = Modifier.fillMaxWidth(), location = "Oslo", weather = result.data)
                } else {
                    Text("No weather data available")
                }
            }
        }

        Button(
            enabled = !isFetching,
            onClick = { viewModel.data.refetch() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Refresh")
        }
    }
}