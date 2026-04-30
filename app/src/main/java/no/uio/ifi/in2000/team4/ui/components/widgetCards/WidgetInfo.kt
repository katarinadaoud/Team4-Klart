package no.uio.ifi.in2000.team4.ui.components.widgetCards

import androidx.annotation.StringRes

enum class WidgetCategory {
    WEATHER, UV, POLLEN
}

enum class WidgetInfo(
    val id: String,
    val category: WidgetCategory,
    val title: String,
    val actionLabel: String? = null,
    val width: Int
) {
    CURRENT_WEATHER(
        id = "current_weather",
        category = WidgetCategory.WEATHER,
        title = "Været akkuart nå",
        actionLabel = "Se mer detaljer",
        width = 2
    ),
    PRECIPITATION_NEXT_90_MINUTES(
        id = "precipitation_next_90_minutes",
        category = WidgetCategory.WEATHER,
        title = "Precipitation Next 90 Minutes",
        width = 2
    )
}