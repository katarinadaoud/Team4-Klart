package no.uio.ifi.in2000.team4.ui.components.widgets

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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import org.maplibre.android.geometry.LatLng
import java.time.Instant

data class AstronomyUiState(
    val location: LatLng = LatLng(0.0, 0.0),
    val referenceTime: Instant = Instant.now(),
    val sunMovement: QueryState<SunMovement> = QueryState.Loading
)

class SunUpAndDownViewModel : ViewModel() {
    private val sunpositionRepository = SunpositionRepository()

    private val _uiState = MutableStateFlow(AstronomyUiState())
    val uiState = _uiState.asStateFlow()

    // We wrap the repository call in our Query utility for easy state management
    val sunMovementQuery = Query(
        function = {
            sunpositionRepository.getSunMovement(_uiState.value.location)
        },
        scope = viewModelScope
    )

    init {
        // Observe the Query state and pipe it into our local UI state
        viewModelScope.launch {
            sunMovementQuery.state.collect { queryState ->
                _uiState.update { it.copy(sunMovement = queryState) }
            }
        }
    }

    /**
     * Called by the Widget's LaunchedEffect when the global location changes.
     */
    fun updateLocation(location: LatLng) {
        if (_uiState.value.location != location) {
            _uiState.update { it.copy(location = location) }
            sunMovementQuery.refetch()
        }
    }

    /**
     * Called by the Widget's LaunchedEffect when the global reference time changes.
     * Note: Sun data doesn't change hour-to-hour as much as weather,
     * but we update to ensure "today" is correctly calculated.
     */
    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
    }
}


class SunUpAndDownWidget : Widget {
    override val name = "Sun"
    override val id = "astronomy.mini"
    override val size = WidgetSize.OneByOne

    @Composable
    override fun Content(modifier: Modifier, location: LatLng, referenceTime: Instant) {
        val viewModel: SunUpAndDownViewModel = viewModel(key = id)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(location, referenceTime) {
            viewModel.updateLocation(location)
            viewModel.updateReferenceTime(referenceTime)
        }

        Box(modifier = modifier.padding(12.dp), contentAlignment = Alignment.CenterStart) {
            when (val sunQuery = uiState.sunMovement) {
                is QueryState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )

                is QueryState.Error -> Text("!", color = MaterialTheme.colorScheme.error)
                is QueryState.Success -> {
                    val data = sunQuery.data
                    val localZone = java.time.ZoneId.systemDefault()
                    val today = referenceTime.atZone(localZone).toLocalDate()

                    val sunriseStr = data.sunriseTimes.find {
                        try {
                            // Normalize to local time BEFORE checking the date
                            java.time.OffsetDateTime.parse(it)
                                .atZoneSameInstant(localZone)
                                .toLocalDate() == today
                        } catch (e: Exception) {
                            false
                        }
                    }

                    val sunsetStr = data.sunsetTimes.find {
                        try {
                            java.time.OffsetDateTime.parse(it)
                                .atZoneSameInstant(localZone)
                                .toLocalDate() == today
                        } catch (e: Exception) {
                            false
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SunMiniRow(
                            icon = Icons.Outlined.WbSunny,
                            label = stringResource(R.string.astronomy_sunrise), // Using your existing key
                            timeStr = sunriseStr?.let { formatTime(it) } ?: "--:--"
                        )
                        SunMiniRow(
                            icon = Icons.Outlined.WbTwilight,
                            label = stringResource(R.string.astronomy_sunset), // Using your existing key
                            timeStr = sunsetStr?.let { formatTime(it) } ?: "--:--"
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun SunMiniRow(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        label: String,
        timeStr: String
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = timeStr,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    private fun formatTime(isoString: String): String {
        return try {
            java.time.OffsetDateTime.parse(isoString)
                // This is the magic line: it shifts 04:52 (+1) to 05:52 (+2)
                .atZoneSameInstant(java.time.ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        } catch (e: Exception) {
            "--:--"
        }
    }

    override fun detail(location: LatLng, referenceTime: Instant): DetailConfig {
        return DetailConfig.Drawer(
            onDismiss = { },
            content = { modifier ->
                val viewModel: SunUpAndDownViewModel = viewModel(key = id)
                // We'll build the graph here next
                SunPositionDrawerContent(modifier, viewModel)
            }
        )
    }
}

@Composable
fun SunPositionDrawerContent(
    modifier: Modifier = Modifier,
    viewModel: SunUpAndDownViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Simple Title
        Text(
            text = stringResource(R.string.astronomy_sunrise).substringBefore(" ") + " & " + stringResource(
                R.string.astronomy_sunset
            ),
            style = MaterialTheme.typography.headlineSmall
        )

        HorizontalDivider(
            Modifier,
            DividerDefaults.Thickness,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        when (val state = uiState.sunMovement) {
            is QueryState.Success -> {
                val data = state.data
                val today =
                    uiState.referenceTime.atZone(java.time.ZoneId.systemDefault()).toLocalDate()

                val sunriseStr = data.sunriseTimes.find {
                    try {
                        // Shift to local before checking if it's "today"
                        java.time.OffsetDateTime.parse(it)
                            .atZoneSameInstant(java.time.ZoneId.systemDefault())
                            .toLocalDate() == today
                    } catch (e: Exception) {
                        false
                    }
                }

                val sunsetStr = data.sunsetTimes.find {
                    try {
                        java.time.OffsetDateTime.parse(it)
                            .atZoneSameInstant(java.time.ZoneId.systemDefault())
                            .toLocalDate() == today
                    } catch (e: Exception) {
                        false
                    }
                }

                // 3. Just display them. No math, no progress, no arc.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = Color(0xFFFFD600)
                        )
                        Text(
                            stringResource(R.string.astronomy_sunrise),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(text = sunriseStr?.let { formatTime(it) } ?: "--:--",
                            style = MaterialTheme.typography.displaySmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.WbTwilight,
                            contentDescription = null,
                            tint = Color(0xFFFFAB40)
                        )
                        Text(
                            stringResource(R.string.astronomy_sunset),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(text = sunsetStr?.let { formatTime(it) } ?: "--:--",
                            style = MaterialTheme.typography.displaySmall)
                    }
                }
            }

            is QueryState.Loading -> CircularProgressIndicator()
            is QueryState.Error -> Text("Error loading data")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SunArcGraph(progress: Float) {
    val pathColor = MaterialTheme.colorScheme.outlineVariant
    val sunColor = Color(0xFFFFD600) // Golden Yellow

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3.dp.toPx()
            val arcSize = androidx.compose.ui.geometry.Size(size.width, size.height * 2)
            val topLeft = androidx.compose.ui.geometry.Offset(0f, 0f)

            // 1. Draw the horizon line
            drawLine(
                color = pathColor,
                start = androidx.compose.ui.geometry.Offset(0f, size.height),
                end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
            )

            // 2. Draw the dashed arc
            drawArc(
                color = pathColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(
                            10f,
                            10f
                        ), 0f
                    )
                )
            )

            // 3. Calculate Sun Position (Math: angle moves from 180 to 360 degrees)
            val angle = Math.PI + (Math.PI * progress)
            val radiusX = size.width / 2
            val radiusY = size.height

            val sunX = (size.width / 2) + (radiusX * kotlin.math.cos(angle)).toFloat()
            val sunY = size.height + (radiusY * kotlin.math.sin(angle)).toFloat()

            // 4. Draw the Sun
            drawCircle(
                color = sunColor,
                radius = 12.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(sunX, sunY)
            )
        }
    }
}

// Add the formatTime helper if not already available in the scope
private fun formatTime(isoString: String): String {
    return try {
        // 1. Parse string: 2026-04-18T04:52+01:00
        val odt = java.time.OffsetDateTime.parse(isoString)

        // 2. Shift to phone's zone (e.g., +02:00 for Oslo in April)
        // This turns 04:52 into 05:52
        val localTime = odt.atZoneSameInstant(java.time.ZoneId.systemDefault())

        // 3. Format result
        val formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
        localTime.format(formatter)
    } catch (e: Exception) {
        // Fallback: simple substring if parsing dies, though OffsetDateTime is robust
        if (isoString.length >= 16) isoString.substring(11, 16) else "--:--"
    }
}