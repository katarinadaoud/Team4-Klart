package no.uio.ifi.in2000.team4.weather.data.model

enum class WeatherSymbolCode(val apiValue: String) {
    CLEARSKY("clearsky"),
    FAIR("fair"),
    PARTLYCLOUDY("partlycloudy"),
    CLOUDY("cloudy"),

    LIGHTRAINSHOWERS("lightrainshowers"),
    RAINSHOWERS("rainshowers"),
    HEAVYRAINSHOWERS("heavyrainshowers"),

    LIGHTRAINSHOWERSANDTHUNDER("lightrainshowersandthunder"),
    RAINSHOWERSANDTHUNDER("rainshowersandthunder"),
    HEAVYRAINSHOWERSANDTHUNDER("heavyrainshowersandthunder"),

    LIGHTSLEETSHOWERS("lightsleetshowers"),
    SLEETSHOWERS("sleetshowers"),
    HEAVYSLEETSHOWERS("heavysleetshowers"),

    LIGHTSLEETSHOWERSANDTHUNDER("lightssleetshowersandthunder"),
    SLEETSHOWERSANDTHUNDER("sleetshowersandthunder"),
    HEAVYSLEETSHOWERSANDTHUNDER("heavysleetshowersandthunder"),

    LIGHTSNOWSHOWERS("lightsnowshowers"),
    SNOWSHOWERS("snowshowers"),
    HEAVYSNOWSHOWERS("heavysnowshowers"),

    LIGHTSNOWSHOWERSANDTHUNDER("lightssnowshowersandthunder"),
    SNOWSHOWERSANDTHUNDER("snowshowersandthunder"),
    HEAVYSNOWSHOWERSANDTHUNDER("heavysnowshowersandthunder"),

    LIGHTRAIN("lightrain"),
    RAIN("rain"),
    HEAVYRAIN("heavyrain"),

    LIGHTRAINANDTHUNDER("lightrainandthunder"),
    RAINANDTHUNDER("rainandthunder"),
    HEAVYRAINANDTHUNDER("heavyrainandthunder"),

    LIGHTSLEET("lightsleet"),
    SLEET("sleet"),
    HEAVYSLEET("heavysleet"),

    LIGHTSLEETANDTHUNDER("lightsleetandthunder"),
    SLEETANDTHUNDER("sleetandthunder"),
    HEAVYSLEETANDTHUNDER("heavysleetandthunder"),

    LIGHTSNOW("lightsnow"),
    SNOW("snow"),
    HEAVYSNOW("heavysnow"),

    LIGHTSNOWANDTHUNDER("lightsnowandthunder"),
    SNOWANDTHUNDER("snowandthunder"),
    HEAVYSNOWANDTHUNDER("heavysnowandthunder"),

    FOG("fog"),
    UNKNOWN("unknown");

    companion object {
        private val byApiValue = entries.associateBy { it.apiValue }

        fun fromApi(symbolCode: String?): WeatherSymbolCode {
            val normalized = symbolCode
                ?.trim()
                ?.lowercase()
                ?.removeSuffix("_day")
                ?.removeSuffix("_night")
                ?.removeSuffix("_polartwilight")
                ?.takeIf { it.isNotBlank() }
                ?: return UNKNOWN

            return byApiValue[normalized] ?: UNKNOWN
        }
    }
}