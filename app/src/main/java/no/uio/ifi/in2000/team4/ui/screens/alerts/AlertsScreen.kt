package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.theme.Typography

@Composable
fun AlertsScreen(
    modifier: Modifier = Modifier,
    viewModel: AlertsScreenViewModel = viewModel()
) {
    val data by viewModel.data.state.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Alerts", style = Typography.headlineLarge)

        when (val result = data) {
            is QueryState.Loading -> Text("Loading JSON CAP from S3")
            is QueryState.Error -> Text(
                "Error: ${result.exception.message}",
                color = MaterialTheme.colorScheme.error
            )

            is QueryState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(result.data, key = { it.id }) { alert ->
                        WeatherAlertCard(
                            modifier = Modifier.fillMaxWidth(),
                            alert = alert,
                            variant = WeatherAlertCardVariant.Detailed
                        )
                    }
                }
            }
        }
    }
}