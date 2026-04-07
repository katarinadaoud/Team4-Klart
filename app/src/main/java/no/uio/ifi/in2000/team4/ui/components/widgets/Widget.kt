package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import org.maplibre.android.geometry.LatLng
import kotlin.time.Instant

enum class WidgetSize {
    OneByOne,
    TwoByOne,
    TwoByTwo
}

abstract class BaseWidgetViewModel(
    val location: LatLng,
    val time: Instant,
) : ViewModel(), AutoCloseable {
    abstract fun refresh()

    // Per default a widget has no resources that need to be closed
    override fun close() {}
}

interface Widget<T> where T : BaseWidgetViewModel {
    val name: String
    val size: WidgetSize

    fun createViewModel(location: LatLng, time: Instant): T

    @Composable
    fun Content(
        modifier: Modifier,
        viewModel: T
    )
}