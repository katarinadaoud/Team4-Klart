package no.uio.ifi.in2000.team4

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.screens.alerts.AlertsScreen
import no.uio.ifi.in2000.team4.ui.screens.home.HomeScreen
import no.uio.ifi.in2000.team4.ui.screens.map.MapScreen

@Serializable
data object Home

@Serializable
data object Map

@Serializable
data object Alerts

@Composable
fun Team4App(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        startDestination = Home,
        navController = navController,
        modifier = modifier
    ) {
        composable<Home> { HomeScreen() }
        composable<Map> { MapScreen() }
        composable<Alerts> { AlertsScreen() }
    }
}