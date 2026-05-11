package no.uio.ifi.in2000.team4.data.weather.useCase

import no.uio.ifi.in2000.team4.core.model.UserPreferences
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.ForecastTimeStep
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.SunEvent
import no.uio.ifi.in2000.team4.ui.utils.toPreferredUnit
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject

sealed interface HourlyItem {
    data class Weather(
        val label: String,
        val temperature: Int,
        val weatherSymbol: WeatherSymbolCode?,
    ) : HourlyItem

    data class Sunrise(val time: String) : HourlyItem
    data class Sunset(val time: String) : HourlyItem
}

class GetHourlyForecastUseCase @Inject constructor() {

    operator fun invoke(
        forecast: Forecast,
        sunEvents: List<SunEvent>,
        prefs: UserPreferences,
    ): List<HourlyItem> {
        // TODO: Once Location has a proper ZoneId, use it here
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val next24h = forecast.timeStep.filter { step ->
            val time = step.time ?: return@filter false
            time.isAfter(now.minusSeconds(3600)) &&
                    time.isBefore(now.plusSeconds(24 * 3600))
        }
        return buildHourlyItems(next24h, zone, sunEvents, prefs)
    }
}

internal fun buildHourlyItems(
    hourlyData: List<ForecastTimeStep>,
    zone: ZoneId,
    sunEvents: List<SunEvent>,
    prefs: UserPreferences,
): List<HourlyItem> {
    val items = mutableListOf<HourlyItem>()
    val sortedEvents = sunEvents.distinctBy { it.time }.sortedBy { it.time }
    var sunEventIndex = 0

    fun emitSunEvent(event: SunEvent) {
        val zoned = event.time.atZone(zone)
        // Her sikrer vi at 06:00 alltid forblir "6:00" uansett OS-språk:
        val label = String.format(Locale.ENGLISH, "%d:%02d", zoned.hour, zoned.minute)
        items += when (event) {
            is SunEvent.Sunrise -> HourlyItem.Sunrise(label)
            is SunEvent.Sunset -> HourlyItem.Sunset(label)
        }
    }

    hourlyData.forEachIndexed { index, step ->
        val time = step.time ?: return@forEachIndexed
        val zoned = time.atZone(zone)

        // Sikrer at klokkeslett (time) forblir vestlige tall i visningen:
        val label = if (index == 0) "now" else String.format(Locale.ENGLISH, "%d", zoned.hour)

        while (sunEventIndex < sortedEvents.size &&
            sortedEvents[sunEventIndex].time.isBefore(zoned.toInstant())
        ) {
            emitSunEvent(sortedEvents[sunEventIndex])
            sunEventIndex++
        }

        items += HourlyItem.Weather(
            label = label,
            temperature = (step.instant.airTemperature.toPreferredUnit(prefs).amount ?: 0.0).toInt(),
            weatherSymbol = step.next1Hour?.symbolCode,
        )
    }

    while (sunEventIndex < sortedEvents.size) {
        emitSunEvent(sortedEvents[sunEventIndex])
        sunEventIndex++
    }

    return items
}
