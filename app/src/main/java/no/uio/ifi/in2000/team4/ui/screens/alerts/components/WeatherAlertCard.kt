package no.uio.ifi.in2000.team4.ui.screens.alerts.components

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessLevel
import no.uio.ifi.in2000.team4.data.alerts.models.WeatherAlert
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.CapSeverity
import no.uio.ifi.in2000.team4.ui.theme.Typography

@Composable
fun WeatherAlertCard(modifier: Modifier = Modifier, alert: WeatherAlert) {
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
            LevelIndicator(level = alert.level)

            Column {
                val locations = alert.areas.joinToString(", ") { it.areaDesc }

                Text(
                    locations,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(alert.title, style = MaterialTheme.typography.headlineSmall, lineHeight = 1.em)
            }
        }

        Column(modifier = Modifier.padding(top = 16.dp).padding(horizontal = 4.dp)) {
            if(alert.description != null) {
                Text("Beskrivelse", fontWeight = FontWeight.Medium)
                Text(alert.description, lineHeight = 1.2.em)
            }
        }
    }
}

@Composable
fun LevelIndicator(level: AwarenessLevel) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        Text(
            level.code.toString(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.error
        )
    }
}

//        Text(alert.level.toString(), style = Typography.labelLarge)
//        Text(alert.title, style = Typography.headlineMedium)
//
//        val locations = alert.areas.map { it.areaDesc }.joinToString(", ")
//
//        Column(
//            modifier = Modifier.padding(top = 8.dp),
//            verticalArrangement = Arrangement.spacedBy(16.dp),
//        ) {
//            Column {
//                Text("Location: $locations")
//                Text("From: ${alert.effective.from}")
//                Text("To: ${alert.effective.to}")
//            }
//
//            Text(alert.description ?: "No description")
//            Text(alert.instructions ?: "No instructions")
//
//            alert.impacts.forEach {
//                Text(it)
//            }
//
//            Text("Sent: ${alert.sent}")
//        }