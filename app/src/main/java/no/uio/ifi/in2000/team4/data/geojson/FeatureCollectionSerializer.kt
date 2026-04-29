package no.uio.ifi.in2000.team4.data.geojson

import kotlinx.serialization.Contextual
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import org.maplibre.geojson.FeatureCollection

object FeatureCollectionSerializer : KSerializer<FeatureCollection> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("org.maplibre.geojson.FeatureCollection", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: FeatureCollection) {
        encoder.encodeString(value.toJson())
    }

    override fun deserialize(decoder: Decoder): FeatureCollection {
        val jsonDecoder = decoder as JsonDecoder
        return FeatureCollection.fromJson(jsonDecoder.decodeJsonElement().toString())
    }
}

typealias SerializableFeatureCollection = @Contextual FeatureCollection