package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.ui.components.widgets.RenderWidgets
import no.uio.ifi.in2000.team4.ui.theme.Typography

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = viewModel()
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Klart", style = Typography.headlineLarge)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0xff1ce632))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text("MVP", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.padding(top = 16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RenderWidgets(
                modifier = Modifier.fillMaxWidth(),
                widgets = viewModel.widgets,
                viewModels = viewModel.viewModels
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Button(
                onClick = { viewModel.refreshAll() },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Text("Refresh all widgets")
            }
        }
    }
}