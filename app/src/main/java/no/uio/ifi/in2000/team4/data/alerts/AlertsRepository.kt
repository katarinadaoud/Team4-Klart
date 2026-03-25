package no.uio.ifi.in2000.team4.data.alerts

import android.util.Log
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessType.Companion.displayName
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCodes
import no.uio.ifi.in2000.team4.data.alerts.models.Timespan
import no.uio.ifi.in2000.team4.data.alerts.models.WeatherAlert
import kotlin.String

class AlertsRepository {
    private val capDatasource = CapDatasource()
    private val meteoalertDatasource = MeteoalertDatasource()

    suspend fun getAlerts(countryCodes: CountryCodes): List<WeatherAlert> {
        val alertResponse = meteoalertDatasource.getMeteoalerts(countryCodes)

        val alerts = alertResponse.features
            .flatMap { feature -> feature.links }
            .filter { link -> link.type == "application/json" }
            .mapNotNull { link ->
                try {
                    fromJsonUrl(link.href)
                } catch (e: Exception) {
                    Log.e("AlertRepository", "Failed to fetch ${link.href}", e)
                    null
                }
            }

        return alerts.sortedByDescending { it.sent }.distinctBy { it.id }
    }

    suspend fun fromJsonUrl(url: String): WeatherAlert {
        val alert = capDatasource.fromJsonUrl(url)

        val info = alert.getInfoByLanguage("no")
            ?: alert.getInfoByLanguage("en")
            ?: throw Exception("Invariant: No English info provided")

        var title = info.getAwarenessType().displayName()

        // MET has a better description in the eventAwarenessName parameter
        if (alert.sender == "meteorologi@met.no") {
            title = info.getParameter("eventAwarenessName").firstOrNull() ?: title
        }

        return WeatherAlert(
            id = alert.identifier,
            sender = alert.sender,
            sent = alert.sent,
            effective = Timespan(from = info.onset, to = info.expires),

            level = info.getAwarenessLevel(),
            type = info.getAwarenessType(),
            categories = info.category,

            title = title,
            description = info.description,
            instructions = info.instruction,
            impacts = info.getParameter("impacts"),
            link = info.web,

            areas = info.area,
        )
    }
}