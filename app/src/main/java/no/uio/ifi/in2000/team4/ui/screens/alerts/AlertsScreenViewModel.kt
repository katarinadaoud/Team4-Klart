package no.uio.ifi.in2000.team4.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.warnings.CapDatasource

class AlertsScreenViewModel : ViewModel() {
    private val capDatasource = CapDatasource()

    val data = Query({ capDatasource.fromJsonUrl("https://meteo.fra1.digitaloceanspaces.com/api/archive/warnings/09f9126c-d5fa-4bd4-9555-cab0036f0f59.json?AWSAccessKeyId=DO00LYPLJBWUUWC6D6NU&Expires=1773800457&Signature=xBm76AlfhhSMqFI31Zts6xsjoQ0%3D") }, viewModelScope)
}