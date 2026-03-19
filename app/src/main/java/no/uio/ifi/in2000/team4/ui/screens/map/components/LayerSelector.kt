package no.uio.ifi.in2000.team4.ui.screens.map.components

import androidx.compose.foundation.layout.Box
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
import no.uio.ifi.in2000.team4.ui.screens.map.WmsLayer

@Composable
fun LayerSelector(
    activeLayer: WmsLayer,
    onLayerSelected: (WmsLayer) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilledTonalButton(onClick = { expanded = true }) {
            Text(activeLayer.displayName)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            WmsLayer.entries.forEach { layer ->
                DropdownMenuItem(
                    text = { Text(layer.displayName) },
                    onClick = {
                        onLayerSelected(layer)
                        expanded = false
                    }
                )
            }
        }
    }
}
