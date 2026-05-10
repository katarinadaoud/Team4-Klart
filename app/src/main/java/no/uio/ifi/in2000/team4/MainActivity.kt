package no.uio.ifi.in2000.team4

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import no.uio.ifi.in2000.team4.ui.screens.map.shader.WeatherShaderBridge
import no.uio.ifi.in2000.team4.ui.theme.Team4Theme
import org.maplibre.android.MapLibre

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashStart = System.currentTimeMillis()
        installSplashScreen().setKeepOnScreenCondition {
            System.currentTimeMillis() - splashStart < 1000
        }

        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)
        WeatherShaderBridge.loadLibrary()

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            Team4Theme {
                KlartNavigation()
            }
        }
    }
}
