package no.uio.ifi.in2000.team4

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.components.navbar.Navbar
import no.uio.ifi.in2000.team4.ui.components.navbar.NavbarItem
import no.uio.ifi.in2000.team4.ui.screens.home.AlertScreen
import no.uio.ifi.in2000.team4.ui.screens.home.HomeScreen

// Hentet inspirasjon herfra: https://developer.android.com/guide/navigation/use-graph/navigate

/* TODO:
    Prototype: Funksjoner og klasser må legges i egne filer til slutt
    NavHost kan også skilles ut til egen composable, hvis det ikke blir for Uncle Bob
 */

/*
https://developer.android.com/guide/navigation/design/type-safety
// Define a home route that doesn't take any arguments
@Serializable object Home

// Define a profile route that takes an ID
@Serializable
data class Profile(val id: String)
 */


@Serializable
sealed interface Route {
    @Serializable object Home : Route
    @Serializable object Forecast : Route
    @Serializable object Maps : Route
    @Serializable object Alerts : Route
}

// Enum class er kanskje bedre enn data class her. Sikrer mot duplikater og enum class settes vel ved compile time.
enum class BottomNavbarItems(
    val label: String,
    val icon: ImageVector,
    val route: Route
) {
    HOME(label = "Home", icon = Icons.Filled.Home, route = Route.Home),
    FORECAST(label = "Forecast", icon = Icons.Filled.Thunderstorm, route = Route.Forecast),
    MAPS(label = "Maps", icon = Icons.Filled.Map, route = Route.Maps),
    ALERTS(label = "Alerts", icon = Icons.Filled.Warning, route = Route.Alerts)
}

@Serializable
data object Map

@Serializable
data object Alerts

@Composable
fun Team4App() {

    // Setter aktiv navbarItem i bottomBar
    // TODO: Sjekke opp hvordan jeg skal lagre denne.
    var activeNavbarItem by remember { mutableStateOf(BottomNavbarItems.HOME)} // Sjekk opp her: https://github.com/android/codelab-android-compose/blob/end/NavigationCodelab/app/src/main/java/com/example/compose/rally/RallyActivity.kt

    // TODO: Vi er på navigation2. Navigation3 er nytt fra jan 2026. Sjekke ut fordeler og ulemper med nav3?
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

//    val activeNavbarItem = BottomNavbarItems.entries.find { item ->
//        // TODO: Fortsette her
//    }




    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomNavbar(
            activeNavbarItem = activeNavbarItem,
            onNavbarItemClick = { navbarItem ->
                activeNavbarItem = navbarItem
                navController // // https://developer.android.com/codelabs/jetpack-compose-navigation#4
                    .navigate(route = navbarItem.route) {
                        // https://github.com/android/codelab-android-compose/blob/end/NavigationCodelab/app/src/main/java/com/example/compose/rally/RallyNavHost.kt
                        // Avoids building up av large stack of destinations as users select items
                        popUpTo(Route.Home) { saveState = true }
                        // Avoids multiple copies of the same destination on the back stack
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        // TODO: Spm: Er det noe poeng å lage en egen metode for denne?
        NavHost(
            navController = navController,
            startDestination = Route.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Route.Home> { HomeScreen() }
            composable<Route.Forecast> { /* ForecastScreen() */ }
            composable<Route.Maps> { /* MapsScreen() */ }
            composable<Route.Alerts> { AlertScreen() }
        }
    }
}

// Done!
@Composable
fun BottomNavbar(
    activeNavbarItem: BottomNavbarItems,
    onNavbarItemClick: (BottomNavbarItems) -> Unit
) {
    Navbar {
        BottomNavbarItems.entries.forEach { navbarItem  ->
            NavbarItem(
                selected = navbarItem == activeNavbarItem,
                onClick = { onNavbarItemClick(navbarItem) },
                label = navbarItem.label,
                icon = navbarItem.icon
            )
        }
    }
}