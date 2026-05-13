package no.uio.ifi.in2000.team4.data.weather.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.R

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
    FOG,

    @SerialName("unknown")
    UNKNOWN;

    @StringRes
    fun displayNameRes(): Int = when (this) {
        CLEARSKY_DAY -> R.string.weather_symbol_clearsky_day
        CLEARSKY_NIGHT -> R.string.weather_symbol_clearsky_night
        CLEARSKY_POLARTWILIGHT -> R.string.weather_symbol_clearsky_polartwilight
        FAIR_DAY -> R.string.weather_symbol_fair_day
        FAIR_NIGHT -> R.string.weather_symbol_fair_night
        FAIR_POLARTWILIGHT -> R.string.weather_symbol_fair_polartwilight
        PARTLYCLOUDY_DAY -> R.string.weather_symbol_partlycloudy_day
        PARTLYCLOUDY_NIGHT -> R.string.weather_symbol_partlycloudy_night
        PARTLYCLOUDY_POLARTWILIGHT -> R.string.weather_symbol_partlycloudy_polartwilight
        CLOUDY -> R.string.weather_symbol_cloudy
        LIGHTRAINSHOWERS_DAY -> R.string.weather_symbol_lightrainshowers_day
        LIGHTRAINSHOWERS_NIGHT -> R.string.weather_symbol_lightrainshowers_night
        LIGHTRAINSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_lightrainshowers_polartwilight
        RAINSHOWERS_DAY -> R.string.weather_symbol_rainshowers_day
        RAINSHOWERS_NIGHT -> R.string.weather_symbol_rainshowers_night
        RAINSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_rainshowers_polartwilight
        HEAVYRAINSHOWERS_DAY -> R.string.weather_symbol_heavyrainshowers_day
        HEAVYRAINSHOWERS_NIGHT -> R.string.weather_symbol_heavyrainshowers_night
        HEAVYRAINSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_heavyrainshowers_polartwilight
        LIGHTRAINSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_lightrainshowersandthunder_day
        LIGHTRAINSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_lightrainshowersandthunder_night
        LIGHTRAINSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_lightrainshowersandthunder_polartwilight
        RAINSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_rainshowersandthunder_day
        RAINSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_rainshowersandthunder_night
        RAINSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_rainshowersandthunder_polartwilight
        HEAVYRAINSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_heavyrainshowersandthunder_day
        HEAVYRAINSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_heavyrainshowersandthunder_night
        HEAVYRAINSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_heavyrainshowersandthunder_polartwilight
        LIGHTSLEETSHOWERS_DAY -> R.string.weather_symbol_lightsleetshowers_day
        LIGHTSLEETSHOWERS_NIGHT -> R.string.weather_symbol_lightsleetshowers_night
        LIGHTSLEETSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_lightsleetshowers_polartwilight
        SLEETSHOWERS_DAY -> R.string.weather_symbol_sleetshowers_day
        SLEETSHOWERS_NIGHT -> R.string.weather_symbol_sleetshowers_night
        SLEETSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_sleetshowers_polartwilight
        HEAVYSLEETSHOWERS_DAY -> R.string.weather_symbol_heavysleetshowers_day
        HEAVYSLEETSHOWERS_NIGHT -> R.string.weather_symbol_heavysleetshowers_night
        HEAVYSLEETSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_heavysleetshowers_polartwilight
        LIGHTSSLEETSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_lightssleetshowersandthunder_day
        LIGHTSSLEETSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_lightssleetshowersandthunder_night
        LIGHTSSLEETSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_lightssleetshowersandthunder_polartwilight
        SLEETSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_sleetshowersandthunder_day
        SLEETSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_sleetshowersandthunder_night
        SLEETSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_sleetshowersandthunder_polartwilight
        HEAVYSLEETSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_heavysleetshowersandthunder_day
        HEAVYSLEETSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_heavysleetshowersandthunder_night
        HEAVYSLEETSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_heavysleetshowersandthunder_polartwilight
        LIGHTSNOWSHOWERS_DAY -> R.string.weather_symbol_lightsnowshowers_day
        LIGHTSNOWSHOWERS_NIGHT -> R.string.weather_symbol_lightsnowshowers_night
        LIGHTSNOWSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_lightsnowshowers_polartwilight
        SNOWSHOWERS_DAY -> R.string.weather_symbol_snowshowers_day
        SNOWSHOWERS_NIGHT -> R.string.weather_symbol_snowshowers_night
        SNOWSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_snowshowers_polartwilight
        HEAVYSNOWSHOWERS_DAY -> R.string.weather_symbol_heavysnowshowers_day
        HEAVYSNOWSHOWERS_NIGHT -> R.string.weather_symbol_heavysnowshowers_night
        HEAVYSNOWSHOWERS_POLARTWILIGHT -> R.string.weather_symbol_heavysnowshowers_polartwilight
        LIGHTSSNOWSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_lightssnowshowersandthunder_day
        LIGHTSSNOWSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_lightssnowshowersandthunder_night
        LIGHTSSNOWSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_lightssnowshowersandthunder_polartwilight
        SNOWSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_snowshowersandthunder_day
        SNOWSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_snowshowersandthunder_night
        SNOWSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_snowshowersandthunder_polartwilight
        HEAVYSNOWSHOWERSANDTHUNDER_DAY -> R.string.weather_symbol_heavysnowshowersandthunder_day
        HEAVYSNOWSHOWERSANDTHUNDER_NIGHT -> R.string.weather_symbol_heavysnowshowersandthunder_night
        HEAVYSNOWSHOWERSANDTHUNDER_POLARTWILIGHT -> R.string.weather_symbol_heavysnowshowersandthunder_polartwilight
        LIGHTRAIN -> R.string.weather_symbol_lightrain
        RAIN -> R.string.weather_symbol_rain
        HEAVYRAIN -> R.string.weather_symbol_heavyrain
        LIGHTRAINANDTHUNDER -> R.string.weather_symbol_lightrainandthunder
        RAINANDTHUNDER -> R.string.weather_symbol_rainandthunder
        HEAVYRAINANDTHUNDER -> R.string.weather_symbol_heavyrainandthunder
        LIGHTSLEET -> R.string.weather_symbol_lightsleet
        SLEET -> R.string.weather_symbol_sleet
        HEAVYSLEET -> R.string.weather_symbol_heavysleet
        LIGHTSLEETANDTHUNDER -> R.string.weather_symbol_lightsleetandthunder
        SLEETANDTHUNDER -> R.string.weather_symbol_sleetandthunder
        HEAVYSLEETANDTHUNDER -> R.string.weather_symbol_heavysleetandthunder
        LIGHTSNOW -> R.string.weather_symbol_lightsnow
        SNOW -> R.string.weather_symbol_snow
        HEAVYSNOW -> R.string.weather_symbol_heavysnow
        LIGHTSNOWANDTHUNDER -> R.string.weather_symbol_lightsnowandthunder
        SNOWANDTHUNDER -> R.string.weather_symbol_snowandthunder
        HEAVYSNOWANDTHUNDER -> R.string.weather_symbol_heavysnowandthunder
        FOG -> R.string.weather_symbol_fog
        UNKNOWN -> R.string.weather_symbol_unknown
    }

    @DrawableRes
    fun iconRes(): Int = when (this) {
        CLEARSKY_DAY -> R.drawable.klart_clearsky
        CLEARSKY_NIGHT -> R.drawable.klart_clearsky_night
        CLEARSKY_POLARTWILIGHT -> R.drawable.klart_clearsky_night
        FAIR_DAY -> R.drawable.klart_clearsky
        FAIR_NIGHT -> R.drawable.klart_clearsky_night
        FAIR_POLARTWILIGHT -> R.drawable.klart_clearsky_night
        PARTLYCLOUDY_DAY -> R.drawable.klart_partlycloudy
        PARTLYCLOUDY_NIGHT -> R.drawable.klart_cloudy_night
        PARTLYCLOUDY_POLARTWILIGHT -> R.drawable.klart_cloudy_night
        CLOUDY -> R.drawable.klart_cloudy
        LIGHTRAINSHOWERS_DAY -> R.drawable.klart_lightrain
        LIGHTRAINSHOWERS_NIGHT -> R.drawable.klart_rain_night
        LIGHTRAINSHOWERS_POLARTWILIGHT -> R.drawable.klart_rain_night
        RAINSHOWERS_DAY -> R.drawable.klart_rain
        RAINSHOWERS_NIGHT -> R.drawable.klart_rain_night
        RAINSHOWERS_POLARTWILIGHT -> R.drawable.klart_rain_night
        HEAVYRAINSHOWERS_DAY -> R.drawable.klart_heavyrain
        HEAVYRAINSHOWERS_NIGHT -> R.drawable.klart_rain_night
        HEAVYRAINSHOWERS_POLARTWILIGHT -> R.drawable.klart_rain_night
        LIGHTRAINSHOWERSANDTHUNDER_DAY -> R.drawable.klart_thunderstorm
        LIGHTRAINSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_thunderstorm
        LIGHTRAINSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_thunderstorm
        RAINSHOWERSANDTHUNDER_DAY -> R.drawable.klart_thunderstorm
        RAINSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_thunderstorm
        RAINSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_thunderstorm
        HEAVYRAINSHOWERSANDTHUNDER_DAY -> R.drawable.klart_thunderstorm
        HEAVYRAINSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_thunderstorm
        HEAVYRAINSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_thunderstorm
        LIGHTSLEETSHOWERS_DAY -> R.drawable.klart_sleet
        LIGHTSLEETSHOWERS_NIGHT -> R.drawable.klart_sleet
        LIGHTSLEETSHOWERS_POLARTWILIGHT -> R.drawable.klart_sleet
        SLEETSHOWERS_DAY -> R.drawable.klart_sleet
        SLEETSHOWERS_NIGHT -> R.drawable.klart_sleet
        SLEETSHOWERS_POLARTWILIGHT -> R.drawable.klart_sleet
        HEAVYSLEETSHOWERS_DAY -> R.drawable.klart_sleet
        HEAVYSLEETSHOWERS_NIGHT -> R.drawable.klart_sleet
        HEAVYSLEETSHOWERS_POLARTWILIGHT -> R.drawable.klart_sleet
        LIGHTSSLEETSHOWERSANDTHUNDER_DAY -> R.drawable.klart_sleet
        LIGHTSSLEETSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_sleet
        LIGHTSSLEETSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_sleet
        SLEETSHOWERSANDTHUNDER_DAY -> R.drawable.klart_sleet
        SLEETSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_sleet
        SLEETSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_sleet
        HEAVYSLEETSHOWERSANDTHUNDER_DAY -> R.drawable.klart_sleet
        HEAVYSLEETSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_sleet
        HEAVYSLEETSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_sleet
        LIGHTSNOWSHOWERS_DAY -> R.drawable.klart_snow
        LIGHTSNOWSHOWERS_NIGHT -> R.drawable.klart_snow
        LIGHTSNOWSHOWERS_POLARTWILIGHT -> R.drawable.klart_snow
        SNOWSHOWERS_DAY -> R.drawable.klart_snow
        SNOWSHOWERS_NIGHT -> R.drawable.klart_snow
        SNOWSHOWERS_POLARTWILIGHT -> R.drawable.klart_snow
        HEAVYSNOWSHOWERS_DAY -> R.drawable.klart_heavysnow
        HEAVYSNOWSHOWERS_NIGHT -> R.drawable.klart_heavysnow
        HEAVYSNOWSHOWERS_POLARTWILIGHT -> R.drawable.klart_heavysnow
        LIGHTSSNOWSHOWERSANDTHUNDER_DAY -> R.drawable.klart_thunderstorm_snow
        LIGHTSSNOWSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_thunderstorm_snow
        LIGHTSSNOWSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_thunderstorm_snow
        SNOWSHOWERSANDTHUNDER_DAY -> R.drawable.klart_thunderstorm_snow
        SNOWSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_thunderstorm_snow
        SNOWSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_thunderstorm_snow
        HEAVYSNOWSHOWERSANDTHUNDER_DAY -> R.drawable.klart_thunderstorm_snow
        HEAVYSNOWSHOWERSANDTHUNDER_NIGHT -> R.drawable.klart_thunderstorm_snow
        HEAVYSNOWSHOWERSANDTHUNDER_POLARTWILIGHT -> R.drawable.klart_thunderstorm_snow
        LIGHTRAIN -> R.drawable.klart_lightrain
        RAIN -> R.drawable.klart_rain
        HEAVYRAIN -> R.drawable.klart_heavyrain
        LIGHTRAINANDTHUNDER -> R.drawable.klart_thunderstorm
        RAINANDTHUNDER -> R.drawable.klart_thunderstorm
        HEAVYRAINANDTHUNDER -> R.drawable.klart_thunderstorm
        LIGHTSLEET -> R.drawable.klart_sleet
        SLEET -> R.drawable.klart_sleet
        HEAVYSLEET -> R.drawable.klart_sleet
        LIGHTSLEETANDTHUNDER -> R.drawable.klart_thunderstorm
        SLEETANDTHUNDER -> R.drawable.klart_thunderstorm
        HEAVYSLEETANDTHUNDER -> R.drawable.klart_thunderstorm
        LIGHTSNOW -> R.drawable.klart_snow
        SNOW -> R.drawable.klart_snow
        HEAVYSNOW -> R.drawable.klart_heavysnow
        LIGHTSNOWANDTHUNDER -> R.drawable.klart_thunderstorm_snow
        SNOWANDTHUNDER -> R.drawable.klart_thunderstorm_snow
        HEAVYSNOWANDTHUNDER -> R.drawable.klart_thunderstorm_snow
        FOG -> R.drawable.klart_fog
        UNKNOWN -> R.drawable.klart_unknown // Could not find a suitable icon for unknown
    }
}

