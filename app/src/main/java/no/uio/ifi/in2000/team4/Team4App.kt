package no.uio.ifi.in2000.team4

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.components.navbar.Navbar
import no.uio.ifi.in2000.team4.ui.components.navbar.NavbarItem
import no.uio.ifi.in2000.team4.ui.screens.alerts.AlertsScreen
import no.uio.ifi.in2000.team4.ui.screens.forecast.ForecastScreen
import no.uio.ifi.in2000.team4.ui.screens.home.HomeScreen
import no.uio.ifi.in2000.team4.ui.screens.map.MapScreen

@Serializable
sealed interface Route {
    @Serializable
    object Home : Route

    @Serializable
    object Forecast : Route

    @Serializable
    object Maps : Route

    @Serializable
    object Alerts : Route
}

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

@Composable
fun Team4App() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val activeNavbarItem = BottomNavbarItems.entries.find { item ->
        navBackStackEntry?.destination?.hasRoute(item.route::class) == true
    } ?: BottomNavbarItems.HOME

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavbar(
                activeNavbarItem = activeNavbarItem,
                onNavbarItemClick = { navbarItem ->
                    navController
                        .navigate(route = navbarItem.route) {
                            // Avoids building up av large stack of destinations as users select items
                            popUpTo(Route.Home) { saveState = true }
                            // Avoids multiple copies of the same destination on the back stack
                            launchSingleTop = true
                            // Restore state when re-selecting a previously selected item
                            restoreState = true
                        }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home,
            modifier = Modifier.padding(innerPadding),

            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable<Route.Home> { HomeScreen() }
            composable<Route.Forecast> { ForecastScreen() }
            composable<Route.Maps> { MapScreen() }
            composable<Route.Alerts> { AlertsScreen() }
        }
    }
}

@Composable
fun BottomNavbar(
    activeNavbarItem: BottomNavbarItems,
    onNavbarItemClick: (BottomNavbarItems) -> Unit
) {
    Navbar {
        BottomNavbarItems.entries.forEach { navbarItem ->
            NavbarItem(
                selected = navbarItem == activeNavbarItem,
                onClick = { onNavbarItemClick(navbarItem) },
                label = stringResource(navbarItem.labelRes),
                icon = navbarItem.icon
            )
        }
    }
}