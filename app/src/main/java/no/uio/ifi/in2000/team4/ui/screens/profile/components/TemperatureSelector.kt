package no.uio.ifi.in2000.team4.ui.screens.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.TemperatureUnit
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemperatureSelector(
    options: List<TemperatureUnit>,
    selected: TemperatureUnit,
    onSelect: (TemperatureUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsCard(
        title = stringResource(R.string.profile_temperature_title),
        description = stringResource(R.string.profile_temperature_description),
        modifier = modifier,
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, unit ->
                SegmentedButton(
                    selected = unit == selected,
                    onClick = { onSelect(unit) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size,
                    ),
                    border = BorderStroke(1.dp, AppTheme.weather.onCardBackground),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = AppTheme.weather.onCard,
                        activeContentColor = AppTheme.weather.cardBackground,
                        activeBorderColor = AppTheme.weather.onCardBackground,
                        inactiveContainerColor = AppTheme.weather.cardBackground,
                        inactiveContentColor = AppTheme.weather.onCard,
                        inactiveBorderColor = AppTheme.weather.onCardBackground,
                    ),
                ) {
                    Text(unit.label)
                }
            }
        }
    }
}

private val TemperatureUnit.label: String
    get() = when (this) {
        TemperatureUnit.CELSIUS -> "°C"
        TemperatureUnit.FAHRENHEIT -> "°F"
    }
