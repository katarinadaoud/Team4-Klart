package no.uio.ifi.in2000.team4.ui.screens.map

import androidx.lifecycle.ViewModel
import org.maplibre.android.geometry.LatLng

class MapScreenViewModel : ViewModel() {
    // Current map target
    var target = LatLng(39.8, -98.5)
    
    // Current zoom level
    var zoom = 2.0
    
    // WMS URL for weather overlay
    var wmsUrl = "https://mesonet.agron.iastate.edu/cgi-bin/wms/nexrad/n0r.cgi?" +
            "service=WMS&request=GetMap&layers=nexrad-n0r-900913&format=image/png&transparent=true" +
            "&version=1.1.1&height=256&width=256&srs=EPSG:3857&bbox={bbox-epsg-3857}"
}
