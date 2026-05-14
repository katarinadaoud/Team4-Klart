package no.uio.ifi.in2000.team4.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList // HUSK DENNE IMPORTEN
import androidx.compose.ui.unit.sp

private val baseline = Typography()

// Her lager vi en locale som sier: "Arabisk språk, men med latinske/vestlige tall"
private val arabicLatinLocale = LocaleList("ar-u-nu-latn")

private fun TextStyle.withFlex(weight: FontWeight = fontWeight ?: FontWeight.Normal): TextStyle =
    copy(
        fontFamily = GoogleSansFlex,
        fontWeight = weight,
        localeList = arabicLatinLocale // <--- Her er den nye magien!
    )

val Typography = Typography(
    displayLarge = baseline.displayLarge.withFlex(FontWeight.Normal),
    displayMedium = baseline.displayMedium.withFlex(FontWeight.Normal),
    displaySmall = baseline.displaySmall.withFlex(FontWeight.Normal),
    headlineLarge = baseline.headlineLarge.withFlex(FontWeight.SemiBold),
    headlineMedium = baseline.headlineMedium.withFlex(FontWeight.SemiBold),
    headlineSmall = baseline.headlineSmall.withFlex(FontWeight.SemiBold),
    titleLarge = baseline.titleLarge.withFlex(FontWeight.Medium),
    titleMedium = baseline.titleMedium.withFlex(FontWeight.Medium).copy(
        fontSize = 18.sp
    ),
    titleSmall = baseline.titleSmall.withFlex(FontWeight.Medium),
    bodyLarge = baseline.bodyLarge.withFlex(FontWeight.Normal).copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = baseline.bodyMedium.withFlex(FontWeight.Normal),
    bodySmall = baseline.bodySmall.withFlex(FontWeight.Normal),
    labelLarge = baseline.labelLarge.withFlex(FontWeight.Medium),
    labelMedium = baseline.labelMedium.withFlex(FontWeight.Medium),
    labelSmall = baseline.labelSmall.withFlex(FontWeight.Medium),
)