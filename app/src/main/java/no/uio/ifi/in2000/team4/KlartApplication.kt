package no.uio.ifi.in2000.team4

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.maplibre.android.MapLibre

@HiltAndroidApp
class KlartApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        MapLibre.getInstance(this)

        // TODO: Uncomment after shader is implemented
        // WeatherShaderBridge.loadLibrary()
    }
}