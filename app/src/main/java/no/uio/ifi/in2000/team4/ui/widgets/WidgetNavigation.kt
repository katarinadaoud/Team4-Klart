package no.uio.ifi.in2000.team4.ui.widgets

import androidx.compose.runtime.compositionLocalOf

/**
 * Screen-level navigation callbacks that widgets can invoke without taking
 * the callback through the [Widget.content] signature. Hosts provide an
 * instance via [LocalWidgetNavigation]; widgets read [LocalWidgetNavigation.current]
 * and call the relevant intent.
 *
 * The default no-op instance keeps widgets renderable in previews and
 * isolation tests where no host is wired.
 */
data class WidgetNavigation(
    val openWindMap: () -> Unit = {},
    val openPrecipitationMap: () -> Unit = {},
)

val LocalWidgetNavigation = compositionLocalOf { WidgetNavigation() }
