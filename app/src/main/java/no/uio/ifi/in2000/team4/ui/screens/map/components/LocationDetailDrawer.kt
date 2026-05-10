package no.uio.ifi.in2000.team4.ui.screens.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.geocoding.models.toAddress
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.useCase.LocationDetail
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailDrawer(
    detailState: QueryState<LocationDetail>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (detailState) {
                is QueryState.Loading -> Text("Loading...")
                is QueryState.Error -> Text("Failed to load weather data")
                is QueryState.Success -> DrawerContent(detailState.data)
            }
        }
    }
}

@Composable
private fun DrawerContent(
    detail: LocationDetail,
) {
    val nowcast = detail.nowcast

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(AppTheme.weather.cardBackground)
                .padding(8.dp)
        ) {
            WeatherSymbol(modifier = Modifier.size(32.dp), nowcast.nextHour.weatherSymbol)
        }

        Text(
            detail.place?.name
                ?: detail.place?.toAddress()?.line1
                ?: "",
            style = MaterialTheme.typography.titleLarge
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val temp = nowcast.currentCondition.airTemperature.amount
        if (temp != null) {
            Text(
                stringResource(R.string.format_temperature_degrees, temp),
                style = MaterialTheme.typography.displayLarge,
            )
        }

        Text(
            stringResource(nowcast.nextHour.weatherSymbol.displayNameRes()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            DetailItem(
                label = stringResource(R.string.map_detail_wind),
                value = "${nowcast.currentCondition.windSpeed.amount} m/s",
                modifier = Modifier.weight(1f),
            )
            DetailItem(
                label = stringResource(R.string.map_detail_precip),
                value = "${nowcast.currentCondition.precipitationRate.amount} mm/h",
                modifier = Modifier.weight(1f),
            )
            DetailItem(
                label = stringResource(R.string.map_detail_next_hour_precip),
                value = "${nowcast.nextHour.precipitation.amount} mm",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
