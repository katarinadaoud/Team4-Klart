package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.alerts.CapDatasource

class AlertsScreenViewModel : ViewModel() {
    private val capDatasource = CapDatasource()

    val data = Query({ capDatasource.fromJsonUrl("https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/3cda6ded-1a37-4bf1-8acf-6fe144b66d29.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773858398&Signature=hO222kJaer5nUS076OUrniHoy4Q%3D") }, viewModelScope)
}