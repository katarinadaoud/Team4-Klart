package no.uio.ifi.in2000.team4.data.alerts.models.dtos

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessLevel
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessType
import org.maplibre.geojson.Feature

@Serializable
data class Alerts(
    val alerts: List<WeatherAlert>,
    val areas: Map<String, @Serializable(with = FeatureSerializer::class) Feature>
)

object FeatureSerializer : KSerializer<Feature> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("org.maplibre.geojson.Feature", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Feature) {
        encoder.encodeString(value.toJson())
    }

    override fun deserialize(decoder: Decoder): Feature {
        val jsonDecoder = decoder as JsonDecoder
        return Feature.fromJson(jsonDecoder.decodeJsonElement().toString())
    }
}

@Serializable
data class Timespan(
    val from: String,
    val to: String?,
)

@Serializable
data class AlertArea(
    val name: String,
    val ids: List<String>,
)

@Serializable
data class AlertTitle(
    val short: String,
    val long: String?,
)

@Serializable
data class WeatherAlert(
    val code: List<String>,
    val identifier: String,
    val category: List<CapCategory>,
    val sender: String,
    val sent: String,
    val references: String?,

    val valid: Timespan,

    val title: AlertTitle,

    val urgency: CapUrgency,
    val severity: CapSeverity,
    val certainty: CapCertainty,
    val responseType: List<CapResponseType>,

    val countryCode: String,
    val type: AwarenessType,
    val level: AwarenessLevel,
    val impacts: List<String>,

    val senderName: String,
    val description: String?,
    val instruction: String?,
    val web: String?,
    val contact: String?,

    val areas: List<AlertArea>,
)

@Serializable
enum class CapCategory {
    @SerialName("Geo")
    GEOPHYSICAL,

    @SerialName("Met")
    METEOROLOGICAL,

    @SerialName("Safety")
    SAFETY,

    @SerialName("Security")
    SECURITY,

    @SerialName("Rescue")
    RESCUE,

    @SerialName("Fire")
    FIRE,

    @SerialName("Health")
    HEALTH,

    @SerialName("Env")
    ENVIRONMENTAL,

    @SerialName("Transport")
    TRANSPORT,

    @SerialName("Infra")
    INFRASTRUCTURE,

    @SerialName("CBRNE")
    CBRNE,

    @SerialName("Other")
    OTHER,
}

@Serializable
enum class CapUrgency {
    @SerialName("Immediate")
    IMMEDIATE,

    @SerialName("Expected")
    EXPECTED,

    @SerialName("Future")
    FUTURE,

    @SerialName("Past")
    PAST,

    @SerialName("Unknown")
    UNKNOWN,
}

@Serializable
enum class CapSeverity {
    @SerialName("Extreme")
    EXTREME,

    @SerialName("Severe")
    SEVERE,

    @SerialName("Moderate")
    MODERATE,

    @SerialName("Minor")
    Minor,

    @SerialName("Unknown")
    UNKNOWN,
}

@Serializable
enum class CapCertainty {
    @SerialName("Observed")
    OBSERVED,

    @SerialName("Likely")
    LIKELY,

    @SerialName("Possible")
    POSSIBLE,

    @SerialName("Unlikely")
    UNLIKELY,

    @SerialName("Unknown")
    UNKNOWN,
}

@Serializable
enum class CapResponseType {
    @SerialName("Shelter")
    SHELTER,

    @SerialName("Evacuate")
    EVACUATE,

    @SerialName("Prepare")
    PREPARE,

    @SerialName("Execute")
    EXECUTE,

    @SerialName("Avoid")
    AVOID,

    @SerialName("Monitor")
    MONITOR,

    @SerialName("Assess")
    ASSESS,

    @SerialName("AllClear")
    ALL_CLEAR,

    @SerialName("None")
    NONE,
}
