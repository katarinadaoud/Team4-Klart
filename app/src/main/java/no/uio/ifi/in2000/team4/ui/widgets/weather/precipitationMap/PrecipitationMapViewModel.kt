package no.uio.ifi.in2000.team4.ui.widgets.weather.precipitationMap

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import javax.inject.Inject

@HiltViewModel
class PrecipitationMapViewModel @Inject constructor(
    locationRepository: LocationRepository,
) : ViewModel() {
    val location: Flow<Coordinates> = locationRepository.locationFlow.map { it.coordinates }
}
