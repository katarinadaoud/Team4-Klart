package no.uio.ifi.in2000.team4.ui.utils.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import no.uio.ifi.in2000.team4.core.model.Coordinates

@Composable
fun rememberRequestLocation(
    forceFresh: Boolean = false,
    onLocation: (Coordinates?) -> Unit
): () -> Unit {
    val context = LocalContext.current

    fun forwardLocation(location: Location) {
        onLocation(
            Coordinates(
                latitude = location.latitude,
                longitude = location.longitude,
                altitude = if (location.hasAltitude()) location.altitude else 0.0
            )
        )
    }

    @SuppressLint("MissingPermission")
    fun getLastLocation() {
        LocationServices.getFusedLocationProviderClient(context)
            .lastLocation.addOnSuccessListener { location ->
                if (location != null) forwardLocation(location) else onLocation(null)
            }
    }

    @SuppressLint("MissingPermission")
    fun getCurrentLocation() {
        LocationServices.getFusedLocationProviderClient(context).getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->
            if (location != null) forwardLocation(location) else onLocation(null)
        }
    }

    fun getLocation() {
        if (!forceFresh) {
            getLastLocation()
        } else {
            getCurrentLocation()
        }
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