package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.ui.components.widgets.WidgetRegistry
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import kotlin.time.Clock

class HomeScreenViewModel : ViewModel() {
    val location = OSLO
    private val _time = MutableStateFlow(Clock.System.now())
    val time = _time.asStateFlow()

    val widgets = WidgetRegistry.getAll()

    fun refreshAll() {
        _time.value = Clock.System.now()
    }
}