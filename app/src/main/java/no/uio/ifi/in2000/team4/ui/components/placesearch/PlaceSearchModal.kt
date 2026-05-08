package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.components.placesearch.components.PlaceRow


@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PlaceSearchModal(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onPlaceSelect: (place: Place) -> Unit = {},
    viewModel: PlaceSearchModalViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val state by viewModel.state.collectAsStateWithLifecycle()

    fun dismissSheet() {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            onDismissRequest()
            viewModel.reset()
        }
    }


    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = {},
    ) {
        Column(
            modifier = modifier
                .testTag("modal")
                .fillMaxHeight(0.9f)
                .padding(12.dp)
        ) {
            PlaceSearchContent(
                state = state,
                onDismissRequest = {
                    dismissSheet()
                },
                onTermChange = {
                    viewModel.updateTerm(it)
                },
                onPlaceSelect = {
                    onPlaceSelect(it)
                    dismissSheet()
                }
            )
        }
    }
}

@Composable
fun PlaceSearchContent(
    modifier: Modifier = Modifier,
    state: PlaceSearchState,
    onDismissRequest: () -> Unit = {},
    onTermChange: (term: String) -> Unit = {},
    onPlaceSelect: (place: Place) -> Unit = {}
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    modifier = Modifier.testTag("input"),
                    value = state.term,
                    onValueChange = onTermChange,
                    placeholder = {
                        Text(stringResource(R.string.search_placeholder))
                    }
                )

                if (state.isFetching) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .testTag("fetching_indicator")
                            .size(24.dp)
                    )
                }
            }


            IconButton(
                modifier = Modifier.testTag("close"),
                onClick = onDismissRequest
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val results = state.results) {
            is QueryState.Loading -> Unit
            is QueryState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(results.data) { index, place ->

                        PlaceRow(
                            modifier = Modifier.testTag("result_$index"),
                            place = place,
                            onClick = {
                                onPlaceSelect(place)
                            })
                    }
                }
            }

            is QueryState.Error -> {
                Text(
                    stringResource(R.string.error_with_message, results.exception.message ?: ""),
                    modifier = Modifier.testTag("error"),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview
@Composable
fun PlaceSearchPreview() {
    PlaceSearchModal()
}
