package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import no.uio.ifi.in2000.team4.BuildConfig
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.toLatLng
import no.uio.ifi.in2000.team4.ui.screens.map.WmsLayer
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

private const val PRECIP_SOURCE_ID = "home-precip-source"
private const val PRECIP_LAYER_ID = "home-precip-layer"
private val HEADER_HEIGHT = 45.dp

/**
 * Mirrors [WindMapCard] but renders MET Victoria's precipitation WMS tiles
 * over the same light Protomaps base. Tapping anywhere on the map opens the
 * Maps tab with the precipitation layer pre-selected.
 */
@Composable
internal fun PrecipitationMapCard(
    location: Coordinates,
    locationLabel: String,
    headerPushPx: Float,
    headerAlpha: Float = 1f,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
//        shape = StickyCardShape(topInsetPx = headerPushPx),
        color = AppTheme.weather.cardBackground,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = HEADER_HEIGHT)
                    .background(AppTheme.weather.cardBackground)
                    .padding(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp)),
                ) {
                    EmbeddedPrecipMap(location = location)
                    LocationPin(label = locationLabel, modifier = Modifier.align(Alignment.Center))
                    // Transparent click catcher above the MapView, since the
                    // embedded MapLibre view swallows touch events even with
                    // all gestures disabled.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onClick),
                    )
                }
            }

            PrecipitationMapHeader(headerPushPx = headerPushPx, headerAlpha = headerAlpha)
        }
    }
}

@Composable
private fun PrecipitationMapHeader(headerPushPx: Float, headerAlpha: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = headerPushPx }
            .background(AppTheme.weather.cardBackground),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .alpha(headerAlpha)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 12.dp,
                ),
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = null,
                tint = AppTheme.weather.onCardMuted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(R.string.home_precipitation_map_title),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCardMuted,
                    letterSpacing = 0.5.sp,
                ),
            )
        }
        HorizontalDivider(
            color = AppTheme.weather.divider,
            thickness = 0.5.dp,
            modifier = Modifier.alpha(headerAlpha),
        )
    }
}

@Composable
private fun EmbeddedPrecipMap(location: Coordinates) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        // textureMode=true so the map composes correctly underneath the
        // sticky header (SurfaceView mode would draw on its own window).
        val options = MapLibreMapOptions.createFromAttributes(context).textureMode(true)
        MapView(context, options)
    }
    var styleReady by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        mapView.onCreate(null)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    LaunchedEffect(location, styleReady) {
        if (!styleReady) return@LaunchedEffect
        mapView.getMapAsync { map ->
            map.animateCamera(
                CameraUpdateFactory.newLatLngZoom(location.toLatLng(), 6.5),
                600,
            )
        }
    }

    AndroidView(
        factory = {
            mapView.apply {
                getMapAsync { map ->
                    map.uiSettings.apply {
                        isLogoEnabled = false
                        isAttributionEnabled = false
                        isCompassEnabled = false
                        setAllGesturesEnabled(false)
                    }
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(location.latitude, location.longitude))
                        .zoom(6.5)
                        .build()

                    val styleUrl = "https://api.protomaps.com/styles/v5/light/en.json" +
                            "?key=${BuildConfig.PROTOMAPS_API_KEY}"

                    map.setStyle(Style.Builder().fromUri(styleUrl)) { style ->
                        addPrecipLayer(style)
                        styleReady = true
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun LocationPin(label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .alpha(0.95f)
                .clip(RoundedCornerShape(50))
                .background(AppTheme.weather.onCard),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppTheme.weather.onCard,
            ),
        )
    }
}

private fun addPrecipLayer(style: Style) {
    val source = RasterSource(
        PRECIP_SOURCE_ID,
        TileSet("2.1.0", WmsLayer.PRECIPITATION.buildUrlTemplate(null)),
        512,
    )
    style.addSource(source)

    val layer = RasterLayer(PRECIP_LAYER_ID, PRECIP_SOURCE_ID).withProperties(
        PropertyFactory.rasterOpacity(0.85f),
        PropertyFactory.rasterResampling(Property.RASTER_RESAMPLING_LINEAR),
    )
    style.addLayer(layer)
}
