package no.uio.ifi.in2000.team4.data.weather.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class WeatherSymbolCode {

    @SerialName("clearsky_day")
    CLEARSKY_DAY,

    @SerialName("clearsky_night")
    CLEARSKY_NIGHT,

    @SerialName("clearsky_polartwilight")
    CLEARSKY_POLARTWILIGHT,

    @SerialName("fair_day")
    FAIR_DAY,

    @SerialName("fair_night")
    FAIR_NIGHT,

    @SerialName("fair_polartwilight")
    FAIR_POLARTWILIGHT,

    @SerialName("partlycloudy_day")
    PARTLYCLOUDY_DAY,

    @SerialName("partlycloudy_night")
    PARTLYCLOUDY_NIGHT,

    @SerialName("partlycloudy_polartwilight")
    PARTLYCLOUDY_POLARTWILIGHT,

    @SerialName("cloudy")
    CLOUDY,

    @SerialName("lightrainshowers_day")
    LIGHTRAINSHOWERS_DAY,

    @SerialName("lightrainshowers_night")
    LIGHTRAINSHOWERS_NIGHT,

    @SerialName("lightrainshowers_polartwilight")
    LIGHTRAINSHOWERS_POLARTWILIGHT,

    @SerialName("rainshowers_day")
    RAINSHOWERS_DAY,

    @SerialName("rainshowers_night")
    RAINSHOWERS_NIGHT,

    @SerialName("rainshowers_polartwilight")
    RAINSHOWERS_POLARTWILIGHT,

    @SerialName("heavyrainshowers_day")
    HEAVYRAINSHOWERS_DAY,

    @SerialName("heavyrainshowers_night")
    HEAVYRAINSHOWERS_NIGHT,

    @SerialName("heavyrainshowers_polartwilight")
    HEAVYRAINSHOWERS_POLARTWILIGHT,

    @SerialName("lightrainshowersandthunder_day")
    LIGHTRAINSHOWERSANDTHUNDER_DAY,

    @SerialName("lightrainshowersandthunder_night")
    LIGHTRAINSHOWERSANDTHUNDER_NIGHT,

    @SerialName("lightrainshowersandthunder_polartwilight")
    LIGHTRAINSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("rainshowersandthunder_day")
    RAINSHOWERSANDTHUNDER_DAY,

    @SerialName("rainshowersandthunder_night")
    RAINSHOWERSANDTHUNDER_NIGHT,

    @SerialName("rainshowersandthunder_polartwilight")
    RAINSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("heavyrainshowersandthunder_day")
    HEAVYRAINSHOWERSANDTHUNDER_DAY,

    @SerialName("heavyrainshowersandthunder_night")
    HEAVYRAINSHOWERSANDTHUNDER_NIGHT,

    @SerialName("heavyrainshowersandthunder_polartwilight")
    HEAVYRAINSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("lightsleetshowers_day")
    LIGHTSLEETSHOWERS_DAY,

    @SerialName("lightsleetshowers_night")
    LIGHTSLEETSHOWERS_NIGHT,

    @SerialName("lightsleetshowers_polartwilight")
    LIGHTSLEETSHOWERS_POLARTWILIGHT,

    @SerialName("sleetshowers_day")
    SLEETSHOWERS_DAY,

    @SerialName("sleetshowers_night")
    SLEETSHOWERS_NIGHT,

    @SerialName("sleetshowers_polartwilight")
    SLEETSHOWERS_POLARTWILIGHT,

    @SerialName("heavysleetshowers_day")
    HEAVYSLEETSHOWERS_DAY,

    @SerialName("heavysleetshowers_night")
    HEAVYSLEETSHOWERS_NIGHT,

    @SerialName("heavysleetshowers_polartwilight")
    HEAVYSLEETSHOWERS_POLARTWILIGHT,

    @SerialName("lightssleetshowersandthunder_day")
    LIGHTSSLEETSHOWERSANDTHUNDER_DAY,

    @SerialName("lightssleetshowersandthunder_night")
    LIGHTSSLEETSHOWERSANDTHUNDER_NIGHT,

    @SerialName("lightssleetshowersandthunder_polartwilight")
    LIGHTSSLEETSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("sleetshowersandthunder_day")
    SLEETSHOWERSANDTHUNDER_DAY,

    @SerialName("sleetshowersandthunder_night")
    SLEETSHOWERSANDTHUNDER_NIGHT,

    @SerialName("sleetshowersandthunder_polartwilight")
    SLEETSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("heavysleetshowersandthunder_day")
    HEAVYSLEETSHOWERSANDTHUNDER_DAY,

    @SerialName("heavysleetshowersandthunder_night")
    HEAVYSLEETSHOWERSANDTHUNDER_NIGHT,

    @SerialName("heavysleetshowersandthunder_polartwilight")
    HEAVYSLEETSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("lightsnowshowers_day")
    LIGHTSNOWSHOWERS_DAY,

    @SerialName("lightsnowshowers_night")
    LIGHTSNOWSHOWERS_NIGHT,

    @SerialName("lightsnowshowers_polartwilight")
    LIGHTSNOWSHOWERS_POLARTWILIGHT,

    @SerialName("snowshowers_day")
    SNOWSHOWERS_DAY,

    @SerialName("snowshowers_night")
    SNOWSHOWERS_NIGHT,

    @SerialName("snowshowers_polartwilight")
    SNOWSHOWERS_POLARTWILIGHT,

    @SerialName("heavysnowshowers_day")
    HEAVYSNOWSHOWERS_DAY,

    @SerialName("heavysnowshowers_night")
    HEAVYSNOWSHOWERS_NIGHT,

    @SerialName("heavysnowshowers_polartwilight")
    HEAVYSNOWSHOWERS_POLARTWILIGHT,

    @SerialName("lightssnowshowersandthunder_day")
    LIGHTSSNOWSHOWERSANDTHUNDER_DAY,

    @SerialName("lightssnowshowersandthunder_night")
    LIGHTSSNOWSHOWERSANDTHUNDER_NIGHT,

    @SerialName("lightssnowshowersandthunder_polartwilight")
    LIGHTSSNOWSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("snowshowersandthunder_day")
    SNOWSHOWERSANDTHUNDER_DAY,

    @SerialName("snowshowersandthunder_night")
    SNOWSHOWERSANDTHUNDER_NIGHT,

    @SerialName("snowshowersandthunder_polartwilight")
    SNOWSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("heavysnowshowersandthunder_day")
    HEAVYSNOWSHOWERSANDTHUNDER_DAY,

    @SerialName("heavysnowshowersandthunder_night")
    HEAVYSNOWSHOWERSANDTHUNDER_NIGHT,

    @SerialName("heavysnowshowersandthunder_polartwilight")
    HEAVYSNOWSHOWERSANDTHUNDER_POLARTWILIGHT,

    @SerialName("lightrain")
    LIGHTRAIN,

    @SerialName("rain")
    RAIN,

    @SerialName("heavyrain")
    HEAVYRAIN,

    @SerialName("lightrainandthunder")
    LIGHTRAINANDTHUNDER,

    @SerialName("rainandthunder")
    RAINANDTHUNDER,

    @SerialName("heavyrainandthunder")
    HEAVYRAINANDTHUNDER,

    @SerialName("lightsleet")
    LIGHTSLEET,

    @SerialName("sleet")
    SLEET,

    @SerialName("heavysleet")
    HEAVYSLEET,

    @SerialName("lightsleetandthunder")
    LIGHTSLEETANDTHUNDER,

    @SerialName("sleetandthunder")
    SLEETANDTHUNDER,

    @SerialName("heavysleetandthunder")
    HEAVYSLEETANDTHUNDER,

    @SerialName("lightsnow")
    LIGHTSNOW,

    @SerialName("snow")
    SNOW,

    @SerialName("heavysnow")
    HEAVYSNOW,

    @SerialName("lightsnowandthunder")
    LIGHTSNOWANDTHUNDER,

    @SerialName("snowandthunder")
    SNOWANDTHUNDER,

    @SerialName("heavysnowandthunder")
    HEAVYSNOWANDTHUNDER,

    @SerialName("fog")
    FOG;

    // TODO: Switch out in favor of a displayNames dict or something similar
    fun displayName(): String =
        name.lowercase()
            .replace(Regex("(?<=[a-z])(?=heavy|light|rain|snow|sleet|shower|thunder|and|cloudy|sky|fair|polar|twilight|fog)"), " ")
            .replace('_', ' ')
            .replaceFirstChar { it.uppercase() }
}