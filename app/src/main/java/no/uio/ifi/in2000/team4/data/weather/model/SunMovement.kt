package no.uio.ifi.in2000.team4.data.weather.model

data class SunMovement(
    val sunriseTimes: List<String>,
    val sunsetTimes: List<String>,
    val isMidnightSun: Boolean,
    val isPolarNight: Boolean
)