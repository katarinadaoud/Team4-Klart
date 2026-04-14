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
import androidx.compose.material3.Surface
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
import no.uio.ifi.in2000.team4.ui.theme.spacing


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
        modifier = modifier.padding(MaterialTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sectionGap)
    ) {
        Text(
            stringResource(R.string.home_title),
            style = Typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap)) {
        viewModel.widgets.forEach { widget ->
            val config = widget.detail(location, time)
            val clickable = config !is DetailConfig.None

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                onClick = { activeDetail = config }
            ) {
                widget.Content(
                    modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                    location = location,
                    referenceTime = time
                )
            }
        }
        Button(onClick = { viewModel.refreshAll() }) {
            Text(stringResource(R.string.home_refresh_all))
        }
    }
}