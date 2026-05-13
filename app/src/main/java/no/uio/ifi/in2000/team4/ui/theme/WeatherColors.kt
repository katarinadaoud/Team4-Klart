package no.uio.ifi.in2000.team4.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import no.uio.ifi.in2000.team4.core.model.ThemePreference


@Immutable
data class WeatherColors(
    val cardBackground: Color,
    val onCard: Color,
    val onCardMuted: Color,
    val divider: Color,
    val skyGradient: List<Color>,
    val sunYellow: Color,
    val onCardBackground: Color,
    val precipitationFill: Color,
)

internal val ClearTheme = WeatherColors(
    cardBackground = Color(0xFF005895),
    onCard = Color(0xFFFFFFFF),
    onCardMuted = Color(0xFFAFDBFF),
    divider = Color(0x1CFFFFFF),
    skyGradient = listOf(Color(0xFF118ADF), Color(0xFF1C83C6), Color(0xFF76BFF8), Color(0xFF9DD4FF)),
    sunYellow = Color(0xFFFFCC00),
    onCardBackground = Color(0xFF2376B9),
    precipitationFill = Color(0xFF00DDFF),
)

internal val OvercastTheme = WeatherColors(
    cardBackground = Color(0xFF2A4051),
    onCard = Color(0xFFFFFFFF),
    onCardMuted = Color(0xFFBACBD7),
    divider = Color(0x1CFFFFFF),
    skyGradient = listOf(Color(0xFF8D9FAD), Color(0xFF274F6D)),
    sunYellow = Color(0xFFFFCC00),
    onCardBackground = Color(0xFF4E677A),
    precipitationFill = Color(0xFF00DDFF),
)

internal val PrecipitationTheme = WeatherColors(
    cardBackground = Color(0xFF1D2B37),
    onCard = Color(0xFFFFFFFF),
    onCardMuted = Color(0xFFB0C8DC),
    divider = Color(0x1CFFFFFF),
    skyGradient = listOf(Color(0xFF687783), Color(0xFF2A4356)),
    sunYellow = Color(0xFFFFCC00),
    onCardBackground = Color(0xFF303D48),
    precipitationFill = Color(0xFF00DDFF),
)

internal val SunriseTheme = WeatherColors(
    cardBackground = Color(0xFF5C3E60),
    onCard = Color(0xFFFFFFFF),
    onCardMuted = Color(0xFFFEF3FF),
    divider = Color(0x1CFFFFFF),
    skyGradient = listOf(Color(0xFF5B618F), Color(0xFFBD7383)),
    sunYellow = Color(0xFFFFCC00),
    onCardBackground = Color(0xFF806284),
    precipitationFill = Color(0xFF00DDFF),
)

internal val NightTheme = WeatherColors(
    cardBackground = Color(0xFF0B0733),
    onCard = Color(0xFFFFFFFF),
    onCardMuted = Color(0xFFB8CEE9),
    divider = Color(0x1CFFFFFF),
    skyGradient = listOf(Color(0xFF241A56), Color(0xFF242D50)),
    sunYellow = Color(0xFFFFCC00),
    onCardBackground = Color(0xFF35427B),
    precipitationFill = Color(0xFF00DDFF),
)


enum class WeatherTheme(val colors: WeatherColors) {
    Clear(ClearTheme),
    Overcast(OvercastTheme),
    Precipitation(PrecipitationTheme),
    Sunrise(SunriseTheme),
    Night(NightTheme),
}

fun ThemePreference.weatherTheme(): WeatherTheme? = when (this) {
    ThemePreference.AUTO -> null
    ThemePreference.CLEAR -> WeatherTheme.Clear
    ThemePreference.OVERCAST -> WeatherTheme.Overcast
    ThemePreference.PRECIPITATION -> WeatherTheme.Precipitation
    ThemePreference.SUNRISE -> WeatherTheme.Sunrise
    ThemePreference.NIGHT -> WeatherTheme.Night
}

object WeatherThemeController {
    var current: WeatherTheme by mutableStateOf(WeatherTheme.Clear)
}

val LocalWeatherColors = staticCompositionLocalOf<WeatherColors> {
    error("WeatherColors not provided — wrap content in Team4Theme")
}

object AppTheme {
    val weather: WeatherColors
        @Composable get() = LocalWeatherColors.current

    val isDark: Boolean
        @Composable get() = WeatherThemeController.current == WeatherTheme.Night
}
