package no.uio.ifi.in2000.team4.data.location

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import no.uio.ifi.in2000.team4.core.model.Location
import javax.inject.Inject
import javax.inject.Singleton

private val Context.locationDataStore: DataStore<Location> by dataStore(
    fileName = "selected_location.json",
    serializer = LocationSerializer,
)

@Singleton
class LocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val locationFlow: Flow<Location> = context.locationDataStore.data

    suspend fun setLocation(location: Location) {
        context.locationDataStore.updateData { location }
    }
}
