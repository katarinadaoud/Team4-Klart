package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.alertWarningIcon
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
internal fun AlertCard(
    alerts: List<WeatherAlert>,
) {
    val primary = alerts.firstOrNull() ?: return
    val iconRes = alertWarningIcon(primary.type, primary.level)
    val levelLabel = stringResource(primary.level.labelRes)

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = levelLabel,
                        tint = androidx.compose.ui.graphics.Color.Unspecified,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = primary.title.short,
                        style = MaterialTheme.typography.titleMedium,
                        color = AppTheme.weather.onCard
                    )
                }

                // TODO: Short human friendly text. One sentence of what + when it started
                primary.description?.takeIf { it.isNotBlank() }?.let { description ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = description.take(160) + if (description.length > 160) "…" else "",
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = AppTheme.weather.onCardMuted,
                        ),
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.home_alert_started,
                        formatStartTime(primary.valid.from),
                    ),
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = AppTheme.weather.onCardMuted,
                    ),
                )

                Text(
                    text = primary.senderName,
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = AppTheme.weather.onCardMuted,
                    ),
                )

                if (alerts.size > 1) {
                    Spacer(Modifier.height(8.dp))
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
    return iso // TODO: Fix this - was crashing app
}
