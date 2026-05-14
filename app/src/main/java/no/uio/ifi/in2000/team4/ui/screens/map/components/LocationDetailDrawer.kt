package no.uio.ifi.in2000.team4.ui.screens.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.geocoding.models.toAddress
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.useCase.LocationDetail
import no.uio.ifi.in2000.team4.data.weather.useCase.TenDayForecastResult
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.widgets.weather.tenDayForecast.TenDayForecastWidgetContent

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
        containerColor = AppTheme.weather.cardBackground,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = AppTheme.weather.onCardMuted)
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DrawerContent(detailState)
        }
    }
}

@Composable
private fun DrawerContent(
    detail: LocationDetail,
) {

    PlaceHeader(placeState = detail.place, tenDayState = detail.tenDay)
    Spacer(Modifier.height(0.dp))

    Box(
        modifier = Modifier.padding(8.dp)
    ) {
        TenDay(tenDayState = detail.tenDay)
    }
}

@Composable
private fun TenDay(tenDayState: QueryState<TenDayForecastResult>) {
    if (tenDayState is QueryState.Success) {
        TenDayForecastWidgetContent(
            days = tenDayState.data.days,
            currentTemp = tenDayState.data.currentTemp,
        )
    }
}

@Composable
private fun PlaceHeader(
    placeState: QueryState<Place?>,
    tenDayState: QueryState<TenDayForecastResult>,
) {
    val todaySymbol = (tenDayState as? QueryState.Success)
        ?.data?.days?.firstOrNull()?.weatherSymbol

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        if (todaySymbol != null) {
            WeatherSymbol(
                modifier = Modifier.size(38.dp),
                symbol = todaySymbol,
            )
        } else {
            Box(Modifier.size(38.dp))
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
                color = AppTheme.weather.onCard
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
                            color = AppTheme.weather.onCard
                        )

                        if (!hasName) {
                            Text(
                                address.line2,
                                color = AppTheme.weather.onCardMuted,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                } else {
                    Text(
                        stringResource(R.string.place_unknown),
                        style = MaterialTheme.typography.titleLarge,
                        lineHeight = 1.em,
                        color = AppTheme.weather.onCard
                    )
                }
            }
        }
    }
}

