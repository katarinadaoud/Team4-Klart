package no.uio.ifi.in2000.team4.data.weather.model

import java.time.Instant

data class Forecast (
    override val updatedAt: Instant?,
//    override val expiresAt: Instant,
    val timeStep: List<ForecastTimeStep>

): Cachable

data class ForecastTimeStep(
    val time: Instant?,
    val instant: ForecastInstant,
    val next1Hour: ForecastInterval?,
    val next6Hour: ForecastInterval?,
    val next12Hour: ForecastInterval?,
)

data class ForecastInstant(
    val airTemperature: Measurement,
    val airTemperaturePercentiles: Percentiles?,
    val airPressureAtSeaLevel: Measurement?,
    val humidity: Measurement,
    val dewPoint: Measurement?,
    val clouds: CloudDetails?,
    val fogFraction: Measurement?,
    val wind: WindDetails,
    val ultravioletIndex: Double?
)

data class CloudDetails(
    val areaFraction: Measurement,
    val highFraction: Measurement?,
    val mediumFraction: Measurement?,
    val lowFraction: Measurement?,
)

data class WindDetails(
    val speed: Measurement,
    val direction: WindDirection?,
    val gust: Measurement?,
    val percentiles: Percentiles?
)

data class ForecastInterval(
    val symbolCode: WeatherSymbolCode,
    val symbolConfidence: String?,
    val precipitation: PrecipitationDetails,
    val probabilityOfThunder: Measurement?,
    val temperatureMin: Measurement?,
    val temperatureMax: Measurement?
)

data class PrecipitationDetails(
    val amount: Measurement,
    val minAmount: Measurement?,
    val maxAmount: Measurement?,
    val probability: Measurement?,
)

data class Percentiles(
    val p10: Measurement,
    val p90: Measurement
)