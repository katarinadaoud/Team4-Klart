package no.uio.ifi.in2000.team4.ui.screens.map

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.ActivityRetainedLifecycle
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import javax.inject.Inject

@ActivityRetainedScoped
class MapViewHolder @Inject constructor(
    @ApplicationContext private val context: Context,
    activityRetainedLifecycle: ActivityRetainedLifecycle,
) {
    private val mapViewLazy = lazy { MapView(context).apply { onCreate(null) } }
    val mapView: MapView by mapViewLazy

    var mapLibreMap: MapLibreMap? by mutableStateOf(null)
    var isStyleInitialized: Boolean by mutableStateOf(false)

    init {
        activityRetainedLifecycle.addOnClearedListener {
            if (mapViewLazy.isInitialized()) mapView.onDestroy()
        }
    }
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface MapViewHolderEntryPoint {
    fun mapViewHolder(): MapViewHolder
}
