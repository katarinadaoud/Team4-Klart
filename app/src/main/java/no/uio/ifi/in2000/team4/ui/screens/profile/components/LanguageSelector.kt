package no.uio.ifi.in2000.team4.ui.screens.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.LanguagePreference
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
fun LanguageSelector(
    options: List<LanguagePreference>,
    selectedTag: String?,
    onSelect: (LanguagePreference) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = options.firstOrNull { it.tag == selectedTag } ?: options.first()
    var menuOpen by remember { mutableStateOf(false) }

    SettingsCard(
        title = stringResource(R.string.profile_language_title),
        description = stringResource(R.string.profile_language_description),
        modifier = modifier,
    ) {
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppTheme.weather.onCardBackground)
                    .clickable { menuOpen = true }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(current.labelRes),
                    color = AppTheme.weather.onCard,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = AppTheme.weather.onCard,
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(stringResource(option.labelRes)) },
                        onClick = {
                            onSelect(option)
                            menuOpen = false
                        },
                    )
                }
            }
        }
    }
}
