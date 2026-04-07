package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import no.uio.ifi.in2000.team4.ui.components.widgets.WidgetRegistry
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import kotlin.time.Clock

class HomeScreenViewModel : ViewModel() {
    private val location = OSLO
    private val time = Clock.System.now()

    val widgets = WidgetRegistry.getAll()

    val viewModels = widgets.map { widget ->
        widget.createViewModel(location, time).also {
            addCloseable(it)
        }
    }

    fun refreshAll() {
        viewModels.forEach { it.refresh() }
    }
}