package no.uio.ifi.in2000.team4.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.ui.theme.Typography
import no.uio.ifi.in2000.team4.ui.data.Result

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = viewModel()
) {
    val data by viewModel.data.collectAsState()

    Column(modifier = modifier.padding(16.dp)) {
        Text("Hello World", style = Typography.headlineLarge)

        if(data is Result.Loading) {
            Text("Loading")
        }

        if(data is Result.Success) {
            val value = (data as Result.Success).data
            Text(value.message)
        }
    }
}