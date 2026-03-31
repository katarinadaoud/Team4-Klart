package no.uio.ifi.in2000.team4.ui.utils.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import org.maplibre.android.geometry.LatLng

@Composable
fun rememberRequestLocation(
    onLocation: (LatLng?) -> Unit
): () -> Unit {
    val context = LocalContext.current

    @SuppressLint("MissingPermission")
    fun getLocation() {
        LocationServices.getFusedLocationProviderClient(context)
            .lastLocation.addOnSuccessListener {
                onLocation(
                    LatLng(
                        it.latitude,
                        it.longitude,
                        altitude = if (it.hasAltitude()) it.altitude else 0.0
                    )
                )
            }

//        LocationServices.getFusedLocationProviderClient(context).getCurrentLocation(
//            Priority.PRIORITY_HIGH_ACCURACY,
//            null
//        ).addOnSuccessListener {
//            onLocation(
//                LatLng(
//                    it.latitude,
//                    it.longitude,
//                    altitude = if (it.hasAltitude()) it.altitude else 0.0
//                )
//            )
//        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getLocation()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) @SuppressLint("MissingPermission") { granted ->
        if (granted) {
            getLocation()
        } else {
            onLocation(null)
        }
    }

    return { launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
}