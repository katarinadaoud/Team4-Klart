package no.uio.ifi.in2000.team4.data.preferences

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import no.uio.ifi.in2000.team4.core.model.TemperatureUnit
import no.uio.ifi.in2000.team4.core.model.ThemePreference
import no.uio.ifi.in2000.team4.core.model.UserPreferences
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<UserPreferences> by dataStore(
    fileName = "user_preferences.json",
    serializer = UserPreferencesSerializer,
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val preferencesFlow: Flow<UserPreferences> = context.userPreferencesDataStore.data

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.userPreferencesDataStore.updateData { it.copy(temperatureUnit = unit) }
    }

    suspend fun setLanguage(tag: String?) {
        AppCompatDelegate.setApplicationLocales(
            if (tag == null) LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(tag)
        )

        context.userPreferencesDataStore.updateData { it.copy(language = tag) }
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.userPreferencesDataStore.updateData { it.copy(theme = theme) }
    }
}
