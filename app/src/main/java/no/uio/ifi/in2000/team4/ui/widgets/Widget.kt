package no.uio.ifi.in2000.team4.ui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.ui.widgets.weather.dayForecast.DayForecastWidget
import java.time.Instant

enum class Widget(
    val displayName: String,
    val size: WidgetSize,
    val category: WidgetCategory,

    val content: @Composable (Modifier, String, Coordinates, Instant) -> Unit,
    val detail: (@Composable (Modifier, String, Coordinates, Instant) -> Unit)? = null,
) {
    DayForecast(
        displayName = "24 Hour Forecast",
        size = WidgetSize.Wide,
        category = WidgetCategory.Weather,
        content = { modifier, key, location, time ->
            DayForecastWidget(modifier, key, location, time)
        }
    )
}

