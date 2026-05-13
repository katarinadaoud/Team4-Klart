package no.uio.ifi.in2000.team4.core.model

import androidx.annotation.StringRes
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.R

@Serializable
enum class LanguagePreference(val tag: String?, @StringRes val labelRes: Int) {
    AUTO(null, R.string.auto),
    ENGLISH("en", R.string.language_english),
    BOKMAL("nb", R.string.language_bokmal),
    NYNORSK("nn", R.string.language_nynorsk),
    ARABIC("ar", R.string.language_arabic),
    GERMAN("de", R.string.language_german),
    CHINESE("zh-CN", R.string.language_chinese),
    FRENCH("fr", R.string.language_french),
    HUNGARIAN("hu", R.string.language_hungarian),
}
