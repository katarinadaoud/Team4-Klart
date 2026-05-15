package no.uio.ifi.in2000.team4.ui.screens.alerts.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.utils.formatLocalizedDateTime
import no.uio.ifi.in2000.team4.ui.utils.rememberIsTalkbackEnabled

enum class WeatherAlertCardVariant {
    Minimal,
    Detailed
}

@Composable
fun WeatherAlertCard(
    modifier: Modifier = Modifier,
    alert: WeatherAlert,
    variant: WeatherAlertCardVariant = WeatherAlertCardVariant.Minimal
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AppTheme.weather.cardBackground)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.semantics(mergeDescendants = true, {}),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Image(
                painter = painterResource(alertWarningIcon(alert.type, alert.level)),
                contentDescription = stringResource(alert.level.labelRes),
                modifier = Modifier.size(48.dp),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(-4.dp)
            ) {
                Text(
                    alert.areas.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.labelLarge,
                    color = AppTheme.weather.onCardMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (variant == WeatherAlertCardVariant.Detailed) {
                        Modifier.clearAndSetSemantics {}
                    } else {
                        Modifier
                    },
                )

                Text(
                    alert.title.short,
                    style = MaterialTheme.typography.headlineSmall,
                    lineHeight = 1.em,
                    color = AppTheme.weather.onCard
                )
            }
        }

        if (variant == WeatherAlertCardVariant.Detailed) {
            AlertDetails(modifier = Modifier.padding(top = 16.dp), alert = alert)
        }
    }
}

@Composable
fun AlertDetails(modifier: Modifier = Modifier, alert: WeatherAlert) {
    Column(
        modifier = modifier
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        alert.title.long?.let {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true, {})
            ) {
                Text(
                    stringResource(R.string.alert_section_title),
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCard
                )
                Text(
                    alert.title.long,
                    color = AppTheme.weather.onCardMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true, {})
        ) {
            Text(
                stringResource(R.string.alert_section_valid),
                fontWeight = FontWeight.Medium,
                color = AppTheme.weather.onCard
            )

            val from = formatLocalizedDateTime(alert.valid.from)
            val to = alert.valid.to?.let {
                formatLocalizedDateTime(it)
            }

            Text(
                if (to != null) "$from – $to" else from,
                color = AppTheme.weather.onCardMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (alert.impacts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true, {})
            ) {
                Text(
                    stringResource(R.string.alert_section_impacts),
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCard
                )
                alert.impacts.forEach {
                    Text(
                        "- $it",
                        color = AppTheme.weather.onCardMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        alert.instruction?.let {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true, {})
            ) {
                Text(
                    stringResource(R.string.alert_section_instructions),
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCard
                )
                Text(
                    it,
                    color = AppTheme.weather.onCardMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }


        alert.description?.let {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true, {})
            ) {
                Text(
                    stringResource(R.string.alert_section_description),
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCard
                )
                Text(
                    it,
                    color = AppTheme.weather.onCardMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }


        val areaNames = alert.areas.joinToString(", ") { it.name }
        if (areaNames.length > 75 || rememberIsTalkbackEnabled()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true, {})
            ) {
                Text(
                    stringResource(R.string.alert_section_areas),
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCard
                )
                Text(
                    areaNames,
                    color = AppTheme.weather.onCardMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true, {})
        ) {
            Text(
                stringResource(R.string.alert_section_issuer),
                fontWeight = FontWeight.Medium,
                color = AppTheme.weather.onCard
            )
            Text(
                alert.senderName,
                color = AppTheme.weather.onCardMuted,
                style = MaterialTheme.typography.bodyMedium
            )

            val uriHandler = LocalUriHandler.current
            Text(
                modifier = Modifier
                    .clearAndSetSemantics {}
                    .clickable {
                        uriHandler.openUri("https://www.meteoalarm.org")
                    },
                text = stringResource(R.string.meteoalarm_via),
                style = MaterialTheme.typography.labelSmall,
                color = AppTheme.weather.precipitationFill,
            )
        }
    }
}