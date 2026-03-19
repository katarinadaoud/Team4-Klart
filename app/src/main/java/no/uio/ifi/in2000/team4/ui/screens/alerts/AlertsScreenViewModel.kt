package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.alerts.AlertsRepository
import no.uio.ifi.in2000.team4.data.query.Query

class AlertsScreenViewModel : ViewModel() {
    private val alertsRepository = AlertsRepository()

    val data = Query({ alertsRepository.fromJsonUrl("https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/ba9af1e0-5e64-46a3-a1b6-178740ddf1ad.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773887487&Signature=unv6MF21O24i3HgAxZxJOi8%2FzA4%3D") }, viewModelScope)
}