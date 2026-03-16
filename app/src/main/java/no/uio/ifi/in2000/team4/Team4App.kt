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
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.components.navbar.Navbar
import no.uio.ifi.in2000.team4.ui.components.navbar.NavbarItem
import no.uio.ifi.in2000.team4.ui.screens.home.HomeScreen

// Hentet inspirasjon herfra: https://developer.android.com/guide/navigation/use-graph/navigate

/* TODO:
    Prototype: Funksjoner og klasser må legges i egne filer til slutt
    NavHost kan også skilles ut til egen composable
 */
@Serializable
/* data */ object Home

// Denne løser ennå ikke onClick. Screens og top/bottom bar bør i følge Android ikke kjenne til navController
enum class BottomNavbarItems(val label: String, val icon: ImageVector) {
    HOME(label = "Home", icon = Icons.Filled.Home),
    FORECAST(label = "Forecast", icon = Icons.Filled.Thunderstorm),
    MAPS(label = "Maps", icon = Icons.Filled.Map),
    ALERTS(label = "Alerts", icon = Icons.Filled.Warning)
}

@Serializable
data object Map

@Serializable
data object Alerts

@Composable
fun Team4App() {
    val navController = rememberNavController()

    // Setter "startskjerm" i bottomBar
    var activeNavbarItem by remember { mutableStateOf(BottomNavbarItems.HOME)}

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomNavbarAuto(
            activeNavbarItem = activeNavbarItem,
            onNavbarItemClick = { activeNavbarItem = it }
            // TODO: Må sendes til navHost.
        ) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Home> { HomeScreen() }
        }
    }
}

// Dårlig navn. Måtte bare ha noe for å skille mellom de to funksjonene mens jeg testet ut løsninger
@Composable
fun BottomNavbarAuto(
    activeNavbarItem: BottomNavbarItems,
    onNavbarItemClick: (BottomNavbarItems) -> Unit
) {
    Navbar {
        BottomNavbarItems.entries.forEach { navbarItem  ->
            NavbarItem(
                selected = navbarItem == activeNavbarItem,
                onClick = {onNavbarItemClick(navbarItem)},
                label = navbarItem.label,
                icon = navbarItem.icon
            )
        }
    }
}

@Composable
fun BottomNavbar() {
    Navbar {
        NavbarItem(
            selected = true,
            onClick = { /* navController.navigate(Home) */ },
            label = "Home",
            icon = Icons.Filled.Home,
        )
        NavbarItem(
            selected = false,
            onClick = {},
            label = "Forecast",
            icon = Icons.Filled.Thunderstorm,
        )
        NavbarItem(
            selected = false,
            onClick = {},
            label = "Maps",
            icon = Icons.Filled.Map,
        )
        NavbarItem(
            selected = false,
            onClick = {},
            label = "Alerts",
            icon = Icons.Filled.Warning,
        )
    }
}