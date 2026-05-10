package no.uio.ifi.in2000.team4.ui.widgets.weather.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCard
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.WeatherAlertCardVariant
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.alertWarningIcon
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.composeColor
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale


/**
 * Weather alerts widget. Owns its own bottom-sheet detail view because the
 * widget contract has no event slot — keeps the widget self-contained.
 *
 * Renders a zero-size placeholder when there are no alerts so screen
 * iteration stays uniform without leaking empty card chrome.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsWidget(
    modifier: Modifier = Modifier,
    key: String,
) {
    val viewModel: AlertsWidgetViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val alerts = uiState.alerts
    if (alerts.isEmpty()) {
        Box(modifier = modifier.size(0.dp))
        return
    }

    var selectedAlert by remember { mutableStateOf<WeatherAlert?>(null) }

    WidgetFrame(modifier = modifier) {
        AlertsWidgetContent(
            alerts = alerts,
            onClick = { selectedAlert = it },
        )
    }

    val active = selectedAlert
    if (active != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { selectedAlert = null },
            sheetState = sheetState,
        ) {
            WeatherAlertCard(
                alert = active,
                variant = WeatherAlertCardVariant.Detailed,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp),
            )
        }
    }
}

@Composable
fun AlertsWidgetContent(
    alerts: List<WeatherAlert>,
    onClick: (WeatherAlert) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = alerts.firstOrNull() ?: return
    val accent = primary.level.composeColor()
    val iconRes = alertWarningIcon(primary.type, primary.level)
    val levelLabel = stringResource(primary.level.labelRes)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick(primary) },
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accent),
            )
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = levelLabel,
                        tint = androidx.compose.ui.graphics.Color.Unspecified,
                        modifier = Modifier.size(32.dp),
                    )
                    Column {
                        Text(
                            text = primary.title.short,
                            style = MaterialTheme.typography.titleMedium,
                            color = AppTheme.weather.onCard
                        )
                    }
                }

                primary.description?.takeIf { it.isNotBlank() }?.let { description ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = description.take(160) + if (description.length > 160) "…" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppTheme.weather.onCardMuted
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = primary.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = AppTheme.weather.onCardMuted
                )

                if (alerts.size > 1) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.home_alert_more, alerts.size - 1),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppTheme.weather.onCard,
                        ),
                    )
                }
            }
        }
    }
}


private fun formatStartTime(iso: String): String {
    val fmt = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.getDefault())
    return runCatching {
        Instant.parse(iso).atZone(ZoneId.systemDefault()).format(fmt)
    }.getOrDefault(iso)
}
