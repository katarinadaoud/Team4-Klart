package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.blur.blurEffect
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.theme.LocalHazeState
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.components.placesearch.components.PlaceRow


@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeApi::class)
fun PlaceSearchModal(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onPlaceSelect: (place: Place) -> Unit = {},
    viewModel: PlaceSearchModalViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val state by viewModel.state.collectAsStateWithLifecycle()
    val hazeState = LocalHazeState.current
    val hazeStyle = HazeMaterials.regular(AppTheme.weather.onCardBackground)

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
        containerColor = Color.Transparent,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Box(
            modifier = modifier
                .testTag("modal")
                .fillMaxHeight(0.85f)
                .let {
                    if (hazeState != null) {
                        it.hazeEffect(state = hazeState) {
                            blurEffect { style = hazeStyle }
                        }
                    } else it.background(AppTheme.weather.cardBackground.copy(alpha = 0.8f))
                }
                .border(
                    width = 1.dp,
                    color = AppTheme.weather.onCard.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                )
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp)
                    .padding(top = 0.dp)
            ) {
                BottomSheetDefaults.DragHandle(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppTheme.weather.onCardMuted,
                )

                PlaceSearchContent(
                    state = state,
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
    onTermChange: (term: String) -> Unit = {},
    onPlaceSelect: (place: Place) -> Unit = {}
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            modifier = Modifier
                .testTag("input")
                .fillMaxWidth(),
            value = state.term,
            onValueChange = onTermChange,
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            leadingIcon = {
                Icon(
                    modifier = Modifier.padding(start = 8.dp),
                    imageVector = Icons.Filled.Search,
                    tint = AppTheme.weather.onCardMuted,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (state.isFetching) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .testTag("fetching_indicator")
                            .size(20.dp),
                        strokeWidth = 2.dp,
                        color = AppTheme.weather.precipitationFill
                    )
                }
            },
            placeholder = {
                Text(
                    stringResource(R.string.search_placeholder),
                    color = AppTheme.weather.onCardMuted,
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = AppTheme.weather.cardBackground.copy(alpha = 0.5f),
                unfocusedContainerColor = AppTheme.weather.cardBackground.copy(alpha = 0.35f),
                focusedTextColor = AppTheme.weather.onCard,
                unfocusedTextColor = AppTheme.weather.onCard,
                cursorColor = AppTheme.weather.onCard,
            ),
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (val results = state.results) {
            is QueryState.Loading -> EmptyState()
            is QueryState.Success -> if (results.data.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(results.data) { index, place ->
                        val last = results.data.lastIndex
                        val shape = when {
                            results.data.size == 1 -> RoundedCornerShape(20.dp)
                            index == 0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            index == last -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                            else -> RoundedCornerShape(0.dp)
                        }
                        PlaceRow(
                            modifier = Modifier.testTag("result_$index"),
                            place = place,
                            shape = shape,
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

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.search_empty_state),
            color = AppTheme.weather.onCardMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview
@Composable
fun PlaceSearchPreview() {
    PlaceSearchModal()
}
