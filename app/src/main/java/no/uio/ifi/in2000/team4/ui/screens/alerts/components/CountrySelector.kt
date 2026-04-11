package no.uio.ifi.in2000.team4.ui.screens.alerts.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.CountryCode

@Composable
fun CountrySelector(
    modifier: Modifier = Modifier,
    enabled : Boolean = true,
    selectedCountry: CountryCode,
    onCountrySelected: (CountryCode) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        FilledTonalButton(
            enabled = enabled,
            onClick = { expanded = true },
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 8.dp
            )
        ) {
            Text(stringResource(selectedCountry.labelRes))
            Spacer(Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = stringResource(R.string.cd_select_country),
                modifier = Modifier.size(14.dp)
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CountryCode.entries.forEach { countryCode ->
                DropdownMenuItem(
                    text = { Text(stringResource(selectedCountry.labelRes)) },
                    onClick = {
                        onCountrySelected(countryCode)
                        expanded = false
                    }
                )
            }
        }
    }
}
