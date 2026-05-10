package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.CountrySelector
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.theme.Typography

@Composable
fun AlertsScreen(
    modifier: Modifier = Modifier,
    viewModel: AlertsScreenViewModel = hiltViewModel()
) {
    val selectedCountry by viewModel.selectedCountry.collectAsStateWithLifecycle()
    val data by viewModel.filteredAlerts.collectAsStateWithLifecycle()
    val isFetching by viewModel.data.isFetching.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 16.dp, top = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.alerts_title), style = Typography.headlineLarge)
            CountrySelector(
                enabled = !isFetching,
                selectedCountry = selectedCountry,
                onCountrySelected = {
                    viewModel.selectCountry(it)
                }
            )
        }

        if (data is QueryState.Success && isFetching) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        when (val result = data) {
            is QueryState.Loading -> {
                Box(
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .fillMaxSize()
                )
            }

            is QueryState.Error -> Text(
                stringResource(R.string.error_with_message, result.exception.message ?: ""),
                color = MaterialTheme.colorScheme.error
            )

            is QueryState.Success -> {
                if (result.data.isEmpty()) {
                    return Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.alerts_empty_state))

                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(result.data) { alert ->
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