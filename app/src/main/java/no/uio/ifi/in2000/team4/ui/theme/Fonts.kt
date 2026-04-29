package no.uio.ifi.in2000.team4.ui.theme

import android.os.Build
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import no.uio.ifi.in2000.team4.R

private val staticFallback = FontFamily(
    Font(R.font.googlesansflex_regular, FontWeight.Normal),
    Font(R.font.googlesansflex_regular, FontWeight.Medium),
    Font(R.font.googlesansflex_regular, FontWeight.SemiBold),
    Font(R.font.googlesansflex_regular, FontWeight.Bold),
)

@OptIn(ExperimentalTextApi::class)
private fun variableFont(weight: FontWeight, width: Float = 100f): Font = Font(
    resId = R.font.googlesansflex_variable,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.width(width),
        FontVariation.slant(0f),
    ),
)

@OptIn(ExperimentalTextApi::class)
val GoogleSansFlex: FontFamily = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    FontFamily(
        variableFont(FontWeight.Light),
        variableFont(FontWeight.Normal),
        variableFont(FontWeight.Medium),
        variableFont(FontWeight.SemiBold),
        variableFont(FontWeight.Bold),
    )
} else {
    staticFallback
}
