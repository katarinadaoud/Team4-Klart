package no.uio.ifi.in2000.team4

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import no.uio.ifi.in2000.team4.ui.screens.map.shader.WeatherShaderBridge
import org.maplibre.android.MapLibre

@HiltAndroidApp
class KlartApplication : Application() {
    override fun onCreate() {
        super.onCreate()

         MapLibre.getInstance(this)
         WeatherShaderBridge.loadLibrary()
    }
}