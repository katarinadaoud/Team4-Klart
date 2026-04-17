package no.uio.ifi.in2000.team4.data.geojson

import kotlinx.serialization.Contextual
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import org.maplibre.geojson.Feature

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

typealias SerializableFeature = @Contextual Feature