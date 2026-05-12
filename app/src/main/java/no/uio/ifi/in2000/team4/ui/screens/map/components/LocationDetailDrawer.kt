package no.uio.ifi.in2000.team4.ui.screens.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.geocoding.models.toAddress
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.Nowcast
import no.uio.ifi.in2000.team4.data.weather.useCase.LocationDetail
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailDrawer(
    detailState: LocationDetail,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrimColor = Color.Transparent,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DrawerContent(detailState)
        }
    }
}

@Composable
private fun DrawerContent(
    detail: LocationDetail,
) {

    PlaceHeader(placeState = detail.place, nowcastState = detail.nowcast)
    Spacer(Modifier.height(0.dp))
    Nowcast(nowcastState = detail.nowcast)
}

@Composable
private fun PlaceHeader(
    placeState: QueryState<Place?>,
    nowcastState: QueryState<Nowcast>,
) {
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
                if (nowcastState is QueryState.Success) {
                    WeatherSymbol(
                        modifier = Modifier.size(32.dp),
                        nowcastState.data.nextHour.weatherSymbol,
                    )
                } else {
                    Box(Modifier.size(32.dp))
                }
        }

        when (placeState) {
            is QueryState.Loading -> Text(
                "Loading...",
                style = MaterialTheme.typography.titleLarge,
                lineHeight = 1.em,
            )
            is QueryState.Error -> Text(
                stringResource(R.string.place_unknown),
                style = MaterialTheme.typography.titleLarge,
                lineHeight = 1.em,
            )
            is QueryState.Success -> {
                val place = placeState.data
                if (place != null) {
                    val hasName = place.name != null
                    val address = place.toAddress()

                    Column(
                        verticalArrangement = Arrangement.spacedBy((-4).dp)
                    ) {
                        Text(
                            if (hasName) place.name else address.line1,
                            style = MaterialTheme.typography.titleLarge,
                            lineHeight = 1.em,
                        )

                        if (!hasName) {
                            Text(
                                address.line2,
                                color = MaterialTheme.colorScheme.tertiary,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                } else {
                    Text(
                        stringResource(R.string.place_unknown),
                        style = MaterialTheme.typography.titleLarge,
                        lineHeight = 1.em,
                    )
                }
            }
        }
    }
}

@Composable
private fun Nowcast(nowcastState: QueryState<Nowcast>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (nowcastState) {
            is QueryState.Loading -> Text("Loading...")
            is QueryState.Error -> Text("Failed to load weather data")
            is QueryState.Success -> {
                val nowcast = nowcastState.data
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
