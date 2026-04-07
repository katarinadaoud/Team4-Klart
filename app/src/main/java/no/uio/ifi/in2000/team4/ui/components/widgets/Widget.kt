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

interface Widget<T> where T : ViewModel {
    val name: String
    val size: WidgetSize

    @Composable
    fun Content(
        modifier: Modifier = Modifier,
        location: LatLng,
        referenceTime: Instant
    )
}