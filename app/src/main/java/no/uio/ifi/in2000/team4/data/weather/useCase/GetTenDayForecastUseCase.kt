package no.uio.ifi.in2000.team4.data.weather.useCase

import no.uio.ifi.in2000.team4.core.model.UserPreferences
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.utils.toPreferredUnit
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class DailyForecast(
    val date: LocalDate,
    val highTemp: Int,
    val lowTemp: Int,
    val weatherSymbol: WeatherSymbolCode?,
    val maxGust: Double?,
    val precipitation: Boolean,
)

data class TenDayForecastResult(
    val days: List<DailyForecast>,
    val currentTemp: Int?,
)

class GetTenDayForecastUseCase @Inject constructor() {

    operator fun invoke(forecast: Forecast, prefs: UserPreferences): TenDayForecastResult {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val days = forecast.timeStep
            .filter { it.time != null }
            .groupBy { it.time!!.atZone(zone).toLocalDate() }
            .filter { it.key >= today }
            .toSortedMap()
            .map { (date, steps) ->
                val isToday = date == today

                val weatherSymbol = if (isToday) {
                    val first = steps.firstOrNull()
                    first?.next6Hour?.symbolCode
                        ?: first?.next1Hour?.symbolCode
                        ?: steps.firstNotNullOfOrNull { it.next12Hour?.symbolCode }
                } else {
                    steps.firstNotNullOfOrNull { it.next12Hour?.symbolCode }
                        ?: steps.firstNotNullOfOrNull { it.next6Hour?.symbolCode }
                        ?: steps.firstNotNullOfOrNull { it.next1Hour?.symbolCode }
                }

                DailyForecast(
                    date = date,
                    highTemp = steps.maxOf {
                        it.instant.airTemperature.toPreferredUnit(prefs).amount ?: Double.MIN_VALUE
                    }.toInt(),
                    lowTemp = steps.minOf {
                        it.instant.airTemperature.toPreferredUnit(prefs).amount ?: Double.MAX_VALUE
                    }.toInt(),
                    weatherSymbol = weatherSymbol,
                    maxGust = steps.maxOfOrNull { it.instant.wind.gust?.amount ?: 0.0 },
                    precipitation = steps.any { step ->
                        (step.next1Hour ?: step.next6Hour)?.symbolCode?.name?.let { name ->
                            name.contains("RAIN", true) ||
                                name.contains("SLEET", true) ||
                                name.contains("SNOW", true)
                        } == true
                    },
                )
            }

        return TenDayForecastResult(
            days = days,
            currentTemp = forecast.timeStep.firstOrNull()
                ?.instant?.airTemperature?.toPreferredUnit(prefs)?.amount?.toInt(),
        )
    }
}
