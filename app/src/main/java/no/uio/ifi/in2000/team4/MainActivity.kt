package no.uio.ifi.in2000.team4

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import no.uio.ifi.in2000.team4.data.preferences.UserPreferencesRepository
import no.uio.ifi.in2000.team4.ui.theme.Team4Theme
import no.uio.ifi.in2000.team4.ui.theme.WeatherThemeController
import no.uio.ifi.in2000.team4.ui.theme.weatherTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject lateinit var preferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashStart = System.currentTimeMillis()
        installSplashScreen().setKeepOnScreenCondition {
            System.currentTimeMillis() - splashStart < 1000
        }

        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            LaunchedEffect(Unit) {
                preferencesRepository.preferencesFlow.collect { prefs ->
                    prefs.theme.weatherTheme()?.let { WeatherThemeController.current = it }
                }
            }

            Team4Theme {
                KlartNavigation()
            }
        }
    }
}