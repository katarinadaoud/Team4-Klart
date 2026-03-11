package no.uio.ifi.in2000.team4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.ui.home.HomeScreen
import no.uio.ifi.in2000.team4.ui.theme.Team4Theme

@Serializable
data object Home

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Team4Theme() {
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    NavHost(
                        startDestination = Home,
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<Home> { HomeScreen() }
                    }
                }
            }
        }
    }
}
