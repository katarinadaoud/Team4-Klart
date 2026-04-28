package no.uio.ifi.in2000.team4.ui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import no.uio.ifi.in2000.team4.core.model.Coordinates
import kotlin.time.Instant

enum class Widget(
    val displayName: String,
    val size: WidgetSize,
    val category: WidgetCategory,

    val content: @Composable (String, Coordinates, Instant, Modifier) -> Unit,
    val detail: (@Composable (String, Coordinates, Instant, Modifier) -> Unit)? = null,
) {
    DqyForecast(
        displayName = "24 Hour Forecast",
        size = WidgetSize.Wide,
        category = WidgetCategory.Weather,

        )
}

