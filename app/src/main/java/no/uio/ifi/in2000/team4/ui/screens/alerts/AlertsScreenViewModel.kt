package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.demo.DemoRepository
import no.uio.ifi.in2000.team4.data.query.Query

class AlertsScreenViewModel : ViewModel() {
    private val demoRepository = DemoRepository()

    val data = Query({ demoRepository.getCurrentWeather() }, viewModelScope)
}