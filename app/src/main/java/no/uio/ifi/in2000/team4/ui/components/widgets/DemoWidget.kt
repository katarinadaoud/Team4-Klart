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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import org.maplibre.android.geometry.LatLng
import java.time.LocalDateTime
import kotlin.time.Instant

class DemoWidgetViewModel(location: LatLng, time: Instant) : BaseWidgetViewModel(location, time) {
    val currentTime = Query(
        function = {
            delay((1000L..5000L).random())
            return@Query LocalDateTime.now().toString()
        },
        scope = viewModelScope
    )

    override fun refresh() {
        currentTime.refetch()
    }
}

class DemoWidget : Widget<DemoWidgetViewModel> {
    override val name = "Demo"
    override val size = WidgetSize.TwoByOne

    override fun createViewModel(
        location: LatLng,
        time: Instant
    ): DemoWidgetViewModel {
        return DemoWidgetViewModel(location, time)
    }

    @Composable
    override fun Content(
        modifier: Modifier,
        viewModel: DemoWidgetViewModel
    ) {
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
                    is QueryState.Loading -> {
                        Text("Loading")
                    }

                    is QueryState.Success -> {
                        Text(result.data)
                    }

                    is QueryState.Error -> {
                        Text("Error")
                    }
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