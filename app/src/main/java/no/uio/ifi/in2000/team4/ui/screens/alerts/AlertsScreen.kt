package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AlertsScreen(
    modifier: Modifier = Modifier,
    viewModel: AlertsScreenViewModel = viewModel()
) {
    Text("Alert")
}