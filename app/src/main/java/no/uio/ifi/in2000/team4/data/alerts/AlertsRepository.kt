package no.uio.ifi.in2000.team4.data.alerts

import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.Alerts

class AlertsRepository {
    private val klartDatasource = KlartDatasource()

    suspend fun getAlerts(countryCode: CountryCode): Alerts {
        return klartDatasource.getAlerts()
    }
}
