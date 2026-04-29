package no.uio.ifi.in2000.team4.ui.components.navbar

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.Route

enum class BottomNavbarItems(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val route: Route
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Route.Home),
    FORECAST(R.string.nav_forecast, Icons.Filled.Thunderstorm, Route.Forecast),
    MAPS(R.string.nav_maps, Icons.Filled.Map, Route.Maps),
    ALERTS(R.string.nav_alerts, Icons.Filled.Warning, Route.Alerts)
}