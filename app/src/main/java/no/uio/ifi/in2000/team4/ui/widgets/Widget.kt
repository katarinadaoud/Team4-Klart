package no.uio.ifi.in2000.team4.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.ui.widgets.weather.alerts.AlertsWidget
import no.uio.ifi.in2000.team4.ui.widgets.weather.dayForecast.DayForecastWidget
import no.uio.ifi.in2000.team4.ui.widgets.weather.hourlyForecast.HourlyForecastWidget
import no.uio.ifi.in2000.team4.ui.widgets.weather.precipitationMap.PrecipitationMapWidget
import no.uio.ifi.in2000.team4.ui.widgets.weather.precipitationNowcast.PrecipitationNowcastWidget
import no.uio.ifi.in2000.team4.ui.widgets.weather.tenDayForecast.TenDayForecastWidget
import no.uio.ifi.in2000.team4.ui.widgets.weather.windMap.WindMapWidget

/**
 * Registry of widgets that can be placed on a screen.
 *
 * ### Adding a new widget
 * 1. Create a package under `ui/widgets/<category>/<widgetName>/` containing
 *    a stateful entry composable, a stateless `*Content` composable, and a
 *    `@HiltViewModel`. See [DayForecastWidget] / `DayForecastViewModel` as
 *    the reference shape.
 * 2. Register a new entry in this enum.
 *
 * ### Contract
 * Every widget composable receives a stable [String] `key`. The key controls
 * `hiltViewModelScoped(key)` identity — two widgets with the same key share
 * one ViewModel; with different keys they get independent ones. This is what
 * lets the same widget type appear multiple times on a screen without sharing
 * state. Pick keys that are stable across recomposition (e.g. `"home-hourly"`,
 * not `Instant.now().toString()`).
 *
 * Widgets are responsible for wrapping their visible content in [WidgetFrame]
 * themselves. Screens iterate the registry without knowing whether a given
 * widget needs chrome.
 *
 * Widgets that have no data to show should render a zero-size placeholder
 * (`Box(Modifier.size(0.dp))`) so screen iteration stays uniform without
 * leaking empty card chrome.
 *
 * @property displayNameRes user-facing label for widget pickers and a11y.
 * @property size           layout size class on the host grid.
 * @property category       grouping in the widget picker.
 * @property content        stateful entry composable. See class KDoc for the
 *                          `key` contract.
 */
enum class Widget(
    @StringRes val displayNameRes: Int,
    val size: WidgetSize,
    val category: WidgetCategory,
    val content: @Composable (
        modifier: Modifier,
        key: String,
        location: Coordinates,
    ) -> Unit,
) {
    DAY_FORECAST(
        displayNameRes = R.string.widget_day_forecast_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            DayForecastWidget(modifier, key, location)
        },
    ),

    HOURLY_FORECAST(
        displayNameRes = R.string.widget_hourly_forecast_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            HourlyForecastWidget(modifier, key, location)
        },
    ),

    TEN_DAY_FORECAST(
        displayNameRes = R.string.widget_ten_day_forecast_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            TenDayForecastWidget(modifier, key, location)
        },
    ),

    ALERTS(
        displayNameRes = R.string.widget_alerts_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            AlertsWidget(modifier, key, location)
        },
    ),

    WIND_MAP(
        displayNameRes = R.string.widget_wind_map_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            WindMapWidget(modifier, key, location)
        },
    ),

    PRECIPITATION_MAP(
        displayNameRes = R.string.widget_precipitation_map_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            PrecipitationMapWidget(modifier, key, location)
        },
    ),

    PRECIPITATION_NOWCAST(
        displayNameRes = R.string.widget_precipitation_nowcast_name,
        size = WidgetSize.WIDE,
        category = WidgetCategory.WEATHER,
        content = { modifier, key, location ->
            PrecipitationNowcastWidget(modifier, key, location)
        },
    ),
}
