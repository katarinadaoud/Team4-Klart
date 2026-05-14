package no.uio.ifi.in2000.team4.ui.screens.map.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.ui.screens.map.MapLayer
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
fun LayerSelector(
    activeLayer: MapLayer,
    onLayerSelected: (MapLayer) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilledTonalButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(percent = 50),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = AppTheme.weather.cardBackground.copy(alpha = 0.8f),
                contentColor = AppTheme.weather.onCard,
            ),
            border = BorderStroke(1.dp, AppTheme.weather.onCard.copy(alpha = 0.2f)),
        ) {
            Text(stringResource(activeLayer.labelRes))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            MapLayer.entries.forEach { layer ->
                DropdownMenuItem(
                    text = { Text(stringResource(layer.labelRes)) },
                    onClick = {
                        onLayerSelected(layer)
                        expanded = false
                    }
                )
            }
        }
    }
}
