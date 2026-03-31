package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceSearchModal(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    onDismissRequest: () -> Unit = {},
    onPlaceSelect: (place: Place) -> Unit = {},
    viewModel: PlaceSearchModalViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val state by viewModel.state.collectAsState()

    fun dismissSheet() {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            onDismissRequest()
        }
    }

    if (expanded) {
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
                    placeholder = { Text("Search") }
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
                Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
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
                        val name = place.name ?: listOfNotNull(
                            place.street,
                            place.houseNumber
                        ).joinToString(" ")

                        val remaining = listOfNotNull(
                            place.postCode,
                            place.city ?: place.locality,
                            place.country
                        ).joinToString(", ")

                        Column(
                            modifier = Modifier
                                .testTag("result_$index")
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(8.dp)
                                .clickable {
                                    onPlaceSelect(place)
                                }
                        ) {
                            Text(
                                name,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(remaining, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            is QueryState.Error -> {
                Text(
                    "Error: ${results.exception.message}",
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
    PlaceSearchModal(expanded = true)
}
