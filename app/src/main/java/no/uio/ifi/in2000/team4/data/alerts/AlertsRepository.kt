package no.uio.ifi.in2000.team4.data.alerts

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessType.Companion.displayName
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode
import no.uio.ifi.in2000.team4.data.alerts.models.Timespan
import no.uio.ifi.in2000.team4.data.alerts.models.WeatherAlert

class AlertsRepository {
    private val capDatasource = CapDatasource()
    private val geojsonDatasource = GeojsonDatasource()
    private val meteoalertDatasource = MeteoAlertDatasource()

    suspend fun getAlerts(countryCode: CountryCode): List<WeatherAlert> {
        val alertResponse = meteoalertDatasource.getMeteoAlerts(countryCode)

        // Do not fetch more than 10 alerts at a time to avoid
        // running out of memory.
        val semaphore = Semaphore(10)
        val alerts = coroutineScope {
            alertResponse.features
                .map { alert ->
                    async(Dispatchers.IO) {
                        semaphore.withPermit {
                            val capLink = alert.links.find { it.type == "application/json" }
                            val geojsonLink = alert.links.find { it.type == "application/geo+json" }

                            if (capLink == null || geojsonLink == null) {
                                throw Exception("Invariant: Missing JSON or GeoJSON files for ${alert.uuid}")
                            }

                            try {
                                fromLinks(capLink.href, geojsonLink.href)
                            } catch (e: Exception) {
                                Log.e("AlertRepository", "Failed to fetch ${alert.uuid}", e)
                                null
                            }
                        }
                    }
                }
        }.awaitAll().filterNotNull()

        return alerts.sortedByDescending { it.sent }.distinctBy { it.id }
    }

    suspend fun fromLinks(capUrl: String, geojsonUrl: String): WeatherAlert {
        val alert = capDatasource.fromJsonUrl(capUrl)
        val area = geojsonDatasource.featureFromUrl(geojsonUrl)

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

            area = area,
            areaNames = info.area.map { it.areaDesc }
        )
    }
}
