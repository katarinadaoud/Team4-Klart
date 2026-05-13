package no.uio.ifi.in2000.team4.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.LanguagePreference
import no.uio.ifi.in2000.team4.core.model.TemperatureUnit
import no.uio.ifi.in2000.team4.core.model.ThemePreference
import no.uio.ifi.in2000.team4.ui.screens.profile.components.LanguageSelector
import no.uio.ifi.in2000.team4.ui.screens.profile.components.TemperatureSelector
import no.uio.ifi.in2000.team4.ui.screens.profile.components.ThemePicker
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileScreenViewModel = hiltViewModel(),
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val temperatureOptions = TemperatureUnit.entries.toList()
    val languageOptions = LanguagePreference.entries.toList()
    val themeOptions = ThemePreference.entries.toList()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(AppTheme.weather.skyGradient))
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.displaySmall,
                color = AppTheme.weather.onCard,
            )

            Spacer(Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TemperatureSelector(
                    options = temperatureOptions,
                    selected = preferences.temperatureUnit,
                    onSelect = { viewModel.setTemperatureUnit(it) },
                )

                LanguageSelector(
                    options = languageOptions,
                    selectedTag = preferences.language,
                    onSelect = viewModel::setLanguage,
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppTheme.weather.cardBackground)
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.profile_theme_title),
                            color = AppTheme.weather.onCard,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = stringResource(R.string.profile_theme_description),
                            color = AppTheme.weather.onCardMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )

                        Spacer(Modifier.height(8.dp))

                        ThemePicker(
                            options = themeOptions,
                            selected = preferences.theme,
                            onSelect = viewModel::setTheme,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppTheme.weather.cardBackground)
                        .padding(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.profile_collaboration_title),
                            color = AppTheme.weather.onCardMuted,
                            style = MaterialTheme.typography.labelLarge,
                        )

                        Spacer(Modifier.height(12.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.met_logo),
                                contentDescription = "Meteorologisk institutt",
                                modifier = Modifier.width(240.dp),
                                tint = AppTheme.weather.onCard,
                            )
                            Icon(
                                painter = painterResource(R.drawable.uio_logo),
                                contentDescription = "Universitetet i Oslo",
                                modifier = Modifier.width(320.dp),
                                tint = AppTheme.weather.onCard,
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.profile_collaboration_made_in_norway),
                            color = AppTheme.weather.onCardMuted,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AppTheme.weather.cardBackground)
                        .padding(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.meteoalarm_disclaimer),
                        color = AppTheme.weather.onCardMuted,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }

        }
    }
}
