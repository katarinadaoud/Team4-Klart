package no.uio.ifi.in2000.team4.data.location

import androidx.datastore.core.Serializer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import no.uio.ifi.in2000.team4.core.model.Location
import java.io.InputStream
import java.io.OutputStream

object LocationSerializer : Serializer<Location> {
    override val defaultValue: Location = Location.DEFAULT

    override suspend fun readFrom(input: InputStream): Location = try {
        Json.decodeFromString(Location.serializer(), input.readBytes().decodeToString())
    } catch (_: Exception) {
        defaultValue
    }

    override suspend fun writeTo(t: Location, output: OutputStream) {
        withContext(Dispatchers.IO) {
            output.write(Json.encodeToString(Location.serializer(), t).toByteArray())
        }
    }
}
