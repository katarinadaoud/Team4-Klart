package no.uio.ifi.in2000.team4

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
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
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.components.navbar.Navbar
import no.uio.ifi.in2000.team4.ui.components.navbar.NavbarItem
import no.uio.ifi.in2000.team4.ui.screens.home.HomeScreen
import no.uio.ifi.in2000.team4.ui.screens.map.MapLayer
import no.uio.ifi.in2000.team4.ui.screens.map.MapScreen
import no.uio.ifi.in2000.team4.ui.screens.profile.ProfileScreen

@Serializable
sealed interface Route {
    @Serializable
    object Home : Route

    /**
     * Maps tab. [initialLayer] is the [MapLayer] name to pre-select on entry.
     * Null means "use whatever layer the screen had last"; a non-null value
     * lets deep links (e.g. tapping the home wind card) jump straight to a
     * specific layer.
     */
    @Serializable
    data class Maps(val initialLayer: String? = null) : Route

    @Serializable
    object Profile : Route
}

enum class BottomNavbarItems(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val route: Route
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Route.Home),
    MAPS(R.string.nav_maps, Icons.Filled.Map, Route.Maps()),
    PROFILE(R.string.nav_profile, Icons.Filled.Person, Route.Profile)
}

@Composable
fun KlartNavigation() {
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
            modifier = Modifier.padding(
                PaddingValues(bottom = innerPadding.calculateBottomPadding())
            ),

            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable<Route.Home> {
                HomeScreen(
                    onOpenWindMap = {
                        navController.navigate(
                            Route.Maps(initialLayer = MapLayer.WIND.name),
                        ) {
                            popUpTo(Route.Home) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenPrecipitationMap = {
                        navController.navigate(
                            Route.Maps(initialLayer = MapLayer.PRECIPITATION.name),
                        ) {
                            popUpTo(Route.Home) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable<Route.Maps> { entry ->
                val args = entry.toRoute<Route.Maps>()
                val initialLayer = args.initialLayer
                    ?.let { runCatching { MapLayer.valueOf(it) }.getOrNull() }
                MapScreen(initialLayer = initialLayer)
            }
            composable<Route.Profile> { ProfileScreen() }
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