package no.uio.ifi.in2000.team4.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.ui.theme.Typography
import no.uio.ifi.in2000.team4.data.Result

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = viewModel()
) {
    val data by viewModel.data.state.collectAsStateWithLifecycle()
    val isFetching by viewModel.data.isFetching.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Hello World", style = Typography.headlineLarge)

        when (val result = data) {
            is Result.Loading -> Text("Loading")
            is Result.Error -> Text("Error: ${result.exception.message}", color = MaterialTheme.colorScheme.error)
            is Result.Success -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(result.data.message, modifier = Modifier.padding(16.dp))

                    if(isFetching) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        Button(onClick = { viewModel.refresh() }) {
            Text("Refetch")
        }
    }
}