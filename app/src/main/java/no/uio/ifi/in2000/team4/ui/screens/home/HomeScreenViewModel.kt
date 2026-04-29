package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team4.ui.components.widgets.WidgetRegistry
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import no.uio.ifi.in2000.team4.core.model.Coordinates
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(

) : ViewModel() {
    private val _location = MutableStateFlow(OSLO)
    val location: StateFlow<Coordinates> = _location.asStateFlow()

    private val _time = MutableStateFlow(Instant.now())
    val time = _time.asStateFlow()

    val widgets = WidgetRegistry.getAll()

    fun setLocation(location: Coordinates) {
        _location.value = location
    }

    fun refreshAll() {
        _time.value = Instant.now()
    }
}