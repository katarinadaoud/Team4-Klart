package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import org.maplibre.android.geometry.LatLng
import kotlin.time.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team4.R

/**
 * A demo widget that displays the current time, fetched with a simulated delay.
 *
 * This serves as a reference implementation of the [Widget] interface.
 * Use it as a template when building new widgets:
 * 1. Create a class implementing [Widget]
 * 2. Set [name] [id] (unique ID) and [size]
 * 3. Implement [Content] — the card users see on screen
 * 4. Optionally override [detailConfig] to add a detail view on tap
 *
 * This widget intentionally ignores [location] to demonstrate that
 * not all widgets need every parameter from the screen.
 */

class DemoWidgetViewModel : ViewModel() {
    val currentTime = Query(
        function = {
            delay((1000L..5000L).random())
            return@Query Clock.System.now().toString()
        },
        scope = viewModelScope
    )

    fun onReferenceTimeChange(time: Instant) {
        currentTime.refetch()
    }
}

class DemoWidget : Widget {
    override val name = "Demo"
    override val id = "1"
    override val size = WidgetSize.TwoByOne
    //
    @Composable
    override fun Content(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant
    ) {
        // Just for demo purposes
        // We don't need location
        WidgetContent(modifier, referenceTime)
    }

    @Composable
    fun WidgetContent(
        modifier: Modifier,
        referenceTime: Instant,
        viewModel: DemoWidgetViewModel = viewModel()
    ) {
       LaunchedEffect(referenceTime) {
            viewModel.onReferenceTimeChange(referenceTime)
        }

        val time by viewModel.currentTime.state.collectAsStateWithLifecycle()
        val isFetching by viewModel.currentTime.isFetching.collectAsStateWithLifecycle()

        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                when (val result = time) {
                    is QueryState.Loading -> Text(stringResource(R.string.state_loading))
                    is QueryState.Success -> Text(result.data)
                    is QueryState.Error -> Text(stringResource(R.string.state_error))
                }

                if (isFetching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}