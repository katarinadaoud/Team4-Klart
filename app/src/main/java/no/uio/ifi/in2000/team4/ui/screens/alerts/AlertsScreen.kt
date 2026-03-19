package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.theme.Typography

@Composable
fun AlertsScreen(
    modifier: Modifier = Modifier,
    viewModel: AlertsScreenViewModel = viewModel()
) {
    val scrollState = rememberScrollState()
    val data by viewModel.data.state.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Alerts", style = Typography.headlineLarge)

        when (val result = data) {
            is QueryState.Loading -> Text("Loading JSON CAP from S3")
            is QueryState.Error -> Text("Error: ${result.exception.message}", color = MaterialTheme.colorScheme.error)
            is QueryState.Success -> {
                Column {
                    Text(result.data.level.toString(), style = Typography.labelLarge)
                    Text(result.data.title, style = Typography.headlineMedium)

                    val locations = result.data.areas.map { it.areaDesc }.joinToString(", ")

                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column {
                            Text("Location: $locations")
                            Text("From: ${result.data.effective.from}")
                            Text("To: ${result.data.effective.to}")
                        }

                        Text(result.data.description ?: "No description")
                        Text(result.data.instructions ?: "No instructions")

                        result.data.impacts.forEach {
                            Text(it)
                        }

                        Text("Sent: ${result.data.sent}")
                    }
                }
            }
        }
    }
}