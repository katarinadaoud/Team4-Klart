package no.uio.ifi.in2000.team4.ui.components.navbar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.theme.Team4Theme

@Composable
fun Navbar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val borderColor = AppTheme.weather.onCard.copy(alpha = 0.2f)
    NavigationBar(
        modifier = modifier
            .height(94.dp)
            .drawWithContent {
                drawContent()
                val strokePx = 1.dp.toPx()
                drawLine(
                    color = borderColor,
                    start = Offset(0f, strokePx / 2f),
                    end = Offset(size.width, strokePx / 2f),
                    strokeWidth = strokePx,
                )
            },
        contentColor = MaterialTheme.colorScheme.onSurface,
        containerColor = AppTheme.weather.cardBackground,
        content = content,
        windowInsets = NavigationBarDefaults.windowInsets,
        tonalElevation = 0.dp
    )
}

@Composable
fun RowScope.NavbarItem(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    icon: ImageVector
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        icon = {
            Icon(imageVector = icon,
                contentDescription = stringResource(R.string.cd_navbar_icon, label)
            )
        },
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = AppTheme.weather.onCardBackground,
            selectedIconColor = AppTheme.weather.onCard,
            selectedTextColor = AppTheme.weather.onCard,
            unselectedIconColor = AppTheme.weather.onCardMuted,
            unselectedTextColor = AppTheme.weather.onCardMuted,
        ),
    )
}

@Preview
@Composable
fun NavigationBarPreview() {
    Team4Theme {
        Navbar {
            NavbarItem(
                selected = true,
                onClick = {},
                label = "Home",
                icon = Icons.Filled.Home,
            )

            NavbarItem(
                selected = false,
                onClick = {},
                label = "Map",
                icon = Icons.Filled.Map,
            )
        }
    }
}
