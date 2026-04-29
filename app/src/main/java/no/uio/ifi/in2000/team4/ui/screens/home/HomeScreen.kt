package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import no.uio.ifi.in2000.team4.ui.widgets.Widget
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame
import java.time.Instant

/**
 * As far as @author has found, there is no suitable way to define a contract
 * for which elements a Composable must contain, since interface inheritance
 * should not be used in the UI layer.
 *
 * One alternative is to define a contract through a Slot API. However, as I
 * interpret this pattern, it is better suited for composables that share the
 * same structural shape, such as news articles,
 *
 * In WidgetCardTemplates.kt, I have provided a suggested usage pattern,
 * but I don’t know if this is the correct way to use it,
 * since the weather widgets have a somewhat inconsistent design
 */

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel()
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        WidgetFrame(
            key = "forecast-home",
            location = OSLO,
            time = Instant.now(),
            widget = Widget.DayForecast
        )
    }
}