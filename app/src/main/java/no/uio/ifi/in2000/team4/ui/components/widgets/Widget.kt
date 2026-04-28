package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import no.uio.ifi.in2000.team4.core.model.Coordinates
import java.time.Instant

enum class WidgetSize {
    OneByOne,
    TwoByOne,
    TwoByTwo
}

interface Widget {
    val name: String
    val id: String // Widgets unique ID
    val size: WidgetSize // Size of the widget, defined by the number of columns and rows it takes up

    // The Widget's composable when seen on a screen
    @Composable
    fun Content(
        modifier: Modifier = Modifier,
        location: Coordinates,
        referenceTime: Instant
    )

    // The widget's composable when clicked for a detailed view
    fun detail(location: Coordinates, referenceTime: Instant): DetailConfig {
        return DetailConfig.None
    }
}

sealed interface DetailConfig {
    data object None : DetailConfig
    data class Drawer(val onDismiss: () -> Unit, val content: @Composable (Modifier) -> Unit) :
        DetailConfig

    data class FullScreen(val onDismiss: () -> Unit, val content: @Composable (Modifier) -> Unit) :
        DetailConfig
}