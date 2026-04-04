package no.uio.ifi.in2000.team4.data.alerts.models

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.CapCategory
import org.maplibre.geojson.Feature

@Serializable
data class Timespan(
    val from: String,
    val to: String,
)

@Serializable
data class WeatherAlert(
    val id: String,
    val sender: String,
    val sent: String,
    val effective: Timespan,

    val level: AwarenessLevel,
    val type: AwarenessType,
    val categories: List<CapCategory>,

    val title: String,
    val description: String?,
    val instructions: String?,
    val impacts: List<String>,
    val link: String?,

    @Serializable(with = FeatureSerializer::class)
    val area: Feature,
    val areaNames: List<String>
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