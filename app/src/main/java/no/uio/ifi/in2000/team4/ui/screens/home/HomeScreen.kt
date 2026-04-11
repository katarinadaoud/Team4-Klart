package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.ui.components.widgets.DetailConfig
import no.uio.ifi.in2000.team4.ui.theme.Typography
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import no.uio.ifi.in2000.team4.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = viewModel()
) {
    val time by viewModel.time.collectAsStateWithLifecycle()
    var activeDetail by remember { mutableStateOf<DetailConfig?>(null) }
    val location by viewModel.location.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.home_title), style = Typography.headlineLarge)
        }

        Spacer(modifier = Modifier.padding(top = 16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            viewModel.widgets.forEach { widget ->
                val config = widget.detail(location, time)
                val clickable = config !is DetailConfig.None

                Box(
                    modifier = if (clickable) {
                        Modifier.clickable { activeDetail = config }
                    } else Modifier
                ) {
                    widget.Content(
                        modifier = Modifier.fillMaxWidth(),
                        location = location,
                        referenceTime = time
                    )
                }
            }
        }

        Spacer(modifier = Modifier.padding(top = 16.dp))

        Button(onClick = { viewModel.refreshAll() }) {
            Text(stringResource(R.string.home_refresh_all))
        }
    }

    when (val detail = activeDetail) {
        is DetailConfig.Drawer -> {
            key(detail) {
                ModalBottomSheet(onDismissRequest = {
                    detail.onDismiss()
                    activeDetail = null
                }) {
                    detail.content(Modifier.fillMaxWidth())
                }
            }
        }
        is DetailConfig.FullScreen -> { /* TODO */ }
        is DetailConfig.None, null -> {}
    }
}