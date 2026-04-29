package no.uio.ifi.in2000.team4.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val Blue200 = Color(0xFF76BCF3)
private val Blue300 = Color(0xFF60AFED)
private val Blue500 = Color(0xFF1C7CBB)
private val Blue600 = Color(0xFF0579CB)
private val Blue800 = Color(0xFF0F5A98)
private val Blue950 = Color(0xFF062E4F)

private val SunYellow500 = Color(0xFFFFCC00)
private val Teal400 = Color(0xFF06E2D0)
private val Yellow400 = Color(0xFFFFD900)
private val Indigo400 = Color(0xFF5B6BFB)

private val White = Color(0xFFFFFFFF)
private val White70 = Color(0xB3FFFFFF)
private val White11 = Color(0x1CFFFFFF)

@Immutable
data class WeatherColors(
    val cardBackground: Color,
    val onCard: Color,
    val onCardMuted: Color,
    val divider: Color,
    val skyGradient: List<Color>,
    val sunYellow: Color,
    val tempBarGradient: List<Color>,
    val precipitationFill: Color,
)

internal val LightWeatherColors = WeatherColors(
    cardBackground = Blue800,
    onCard = White,
    onCardMuted = White70,
    divider = White11,
    skyGradient = listOf(Blue600, Blue500, Blue300, Blue200),
    sunYellow = SunYellow500,
    tempBarGradient = listOf(Teal400, Yellow400),
    precipitationFill = Indigo400,
)

// TODO: finalize dark palette with design before enabling dark mode in Team4Theme.
internal val DarkWeatherColors = WeatherColors(
    cardBackground = Blue950,
    onCard = White,
    onCardMuted = White70,
    divider = White11,
    skyGradient = listOf(Blue950, Blue950, Blue950, Blue950),
    sunYellow = SunYellow500,
    tempBarGradient = listOf(Teal400, Yellow400),
    precipitationFill = Indigo400,
)

val LocalWeatherColors = staticCompositionLocalOf<WeatherColors> {
    error("WeatherColors not provided — wrap content in Team4Theme")
}

object AppTheme {
    val weather: WeatherColors
        @Composable get() = LocalWeatherColors.current
}
