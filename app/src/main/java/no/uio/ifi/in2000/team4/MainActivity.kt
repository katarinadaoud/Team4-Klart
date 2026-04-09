package no.uio.ifi.in2000.team4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import no.uio.ifi.in2000.team4.ui.screens.map.shader.ExampleCustomLayer
import no.uio.ifi.in2000.team4.ui.theme.Team4Theme
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        ExampleCustomLayer.loadLibrary()
        enableEdgeToEdge()
        setContent {
            Team4Theme {
                Team4App()
            }
        }
    }
}
