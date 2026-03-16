package no.uio.ifi.in2000.team4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import no.uio.ifi.in2000.team4.ui.components.navbar.Navbar
import no.uio.ifi.in2000.team4.ui.components.navbar.NavbarItem
import no.uio.ifi.in2000.team4.ui.theme.Team4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Team4Theme {
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Navbar {
                            NavbarItem(
                                selected = true,
                                onClick = { navController.navigate(Home) },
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
                ) { innerPadding ->
                    Team4App(navController, Modifier.padding(innerPadding))
                }
            }
        }
    }
}