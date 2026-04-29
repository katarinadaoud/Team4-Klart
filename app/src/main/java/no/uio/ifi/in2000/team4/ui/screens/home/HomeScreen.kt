package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.components.widgets.DetailConfig
import no.uio.ifi.in2000.team4.ui.theme.Typography
import no.uio.ifi.in2000.team4.ui.theme.spacing


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel()
) {
    val time by viewModel.time.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    var activeDetail by remember { mutableStateOf<DetailConfig?>(null) }
    val sheetState = rememberModalBottomSheetState()

    LazyColumn(
        modifier = modifier.padding(horizontal = MaterialTheme.spacing.screenHorizontal),
        contentPadding = PaddingValues(bottom = MaterialTheme.spacing.sectionGap),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap)
    ) {
        stickyHeader {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = Typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = MaterialTheme.spacing.sectionGap)
                )
            }
        }

        items(viewModel.widgets) { widget ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                // Trigger the detail config ONLY when clicked
                onClick = {
                    activeDetail = widget.detail(location, time)
                }
            ) {
                widget.Content(
                    modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                    location = location,
                    referenceTime = time
                )
            }
        }

        item {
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

                is DetailConfig.FullScreen -> { /* TODO */
                }

                is DetailConfig.None, null -> {}
            }
        }

        item {
            Button(onClick = { viewModel.refreshAll() }) {
                Text(stringResource(R.string.home_refresh_all))
            }
        }
    }
    val currentDetail = activeDetail
    if (currentDetail is DetailConfig.Drawer) {
        ModalBottomSheet(
            onDismissRequest = { activeDetail = null },
            sheetState = sheetState // Use the sheetState from the top of the function
        ) {
            // Fix: Call content() directly on the local currentDetail variable
            currentDetail.content(Modifier.fillMaxWidth())
        }
    }
}