package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.geocoding.LocationRepository
import no.uio.ifi.in2000.team4.data.query.Query

@Suppress("unused")
class HomeScreenViewModel : ViewModel() {
    // TODO: Add MVP overview with cards to navigate to aspects
    val locationRepository = LocationRepository()

    val testLocation = "Institutt for informatikk"

    val data = Query(function = { locationRepository.searchLocations(testLocation) }, viewModelScope)
}