package no.uio.ifi.in2000.team4.data.uv.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UvForecastResponseDto(
    val classifications: List<UvClassificationDto>,
    val forecasts: List<UvForecastDto>
)

@Serializable
data class UvClassificationDto(
    val id: Int,
    val min: Double,
    @SerialName("min_Int")
    val minInt: Int,
    val max: Double,
    @SerialName("max_Int")
    val maxInt: Int,
    val name: String
)

@Serializable
data class UvForecastDto(
    val area: String? = null,
    val lat: Double,
    val lng: Double,
    val alt: Double,
    val today: List<UvIndexDto>,
    val tomorrow: List<UvIndexDto>,
    val dayAfterTomorrow: List<UvIndexDto>
)

@Serializable
data class UvIndexDto(
    val ozone: Double,
    val index: Double,
    val albedo: UvAlbedo,
    val octal: UvOctal,
    val classification: Int
)

@Serializable
enum class UvAlbedo {
    @SerialName("nosnow")
    NOSNOW,

    @SerialName("snow")
    SNOW
}

@Serializable
enum class UvOctal {
    @SerialName("sun")
    SUN,

    @SerialName("cloud")
    CLOUD,

    @SerialName("rain")
    RAIN
}
