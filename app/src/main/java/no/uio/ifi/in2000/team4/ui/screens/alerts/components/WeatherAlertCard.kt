package no.uio.ifi.in2000.team4.ui.screens.alerts.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert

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
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(alertWarningIcon(alert.type, alert.level)),
                contentDescription = stringResource(alert.level.labelRes),
                modifier = Modifier.size(48.dp),
            )
            LevelIndicator(level = alert.level)

            Column {
                Text(
                    alert.areas.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    alert.title.short,
                    style = MaterialTheme.typography.headlineSmall,
                    lineHeight = 1.em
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
        if (alert.impacts.isNotEmpty()) {
            Column {
                Text(stringResource(R.string.alert_section_impacts), fontWeight = FontWeight.Medium)
                alert.impacts.forEach {
                    Text(it, lineHeight = 1.2.em)
                }
            }
        }

        alert.instruction?.let {
            Column {
                Text(stringResource(R.string.alert_section_instructions), fontWeight = FontWeight.Medium)
                Text(it, lineHeight = 1.2.em)
            }
        }


        alert.description?.let {
            Column {
                Text(stringResource(R.string.alert_section_description), fontWeight = FontWeight.Medium)
                Text(it, lineHeight = 1.2.em)
            }
        }


        val areaNames = alert.areas.joinToString(", ") { it.name }
        if (areaNames.length > 125) {
            Column {
                Text(stringResource(R.string.alert_section_areas), fontWeight = FontWeight.Medium)
                Text(areaNames, lineHeight = 1.2.em)
            }
        }
    }
}