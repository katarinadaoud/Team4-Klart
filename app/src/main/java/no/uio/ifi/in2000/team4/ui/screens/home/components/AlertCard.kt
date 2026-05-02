package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.WeatherAlert
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.alertWarningIcon
import no.uio.ifi.in2000.team4.ui.screens.alerts.components.composeColor
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HEADER_HEIGHT = 45.dp

@Composable
internal fun AlertCard(
    alerts: List<WeatherAlert>,
    onClick: (WeatherAlert) -> Unit,
    headerPushPx: Float,
    headerAlpha: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val primary = alerts.firstOrNull() ?: return
    val accent = primary.level.composeColor()
    val iconRes = alertWarningIcon(primary.type, primary.level)
    val levelLabel = stringResource(primary.level.labelRes)
    val levelCode = primary.level.code

    Surface(
        modifier = modifier,
        shape = StickyCardShape(topInsetPx = headerPushPx),
        color = AppTheme.weather.cardBackground,
        onClick = { onClick(primary) },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = HEADER_HEIGHT)
                    .background(AppTheme.weather.cardBackground),
            ) {
                // Vertical danger-level ribbon: matches yr.no's level palette
                // and gives the card an unmistakable "yellow / orange / red"
                // read at a glance.
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(accent),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = levelLabel,
                            tint = androidx.compose.ui.graphics.Color.Unspecified,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            DangerLevelChip(
                                color = accent,
                                label = levelLabel,
                                code = levelCode,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = primary.title.short,
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.weather.onCard,
                                ),
                            )
                        }
                    }

                    primary.description?.takeIf { it.isNotBlank() }?.let { description ->
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = description.take(160) + if (description.length > 160) "…" else "",
                            style = TextStyle(
                                fontSize = 13.sp,
                                color = AppTheme.weather.onCardMuted,
                            ),
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.home_alert_started,
                            formatStartTime(primary.valid.from),
                        ),
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = AppTheme.weather.onCardMuted,
                        ),
                    )

                    Text(
                        text = primary.senderName,
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = AppTheme.weather.onCardMuted,
                        ),
                    )

                    if (alerts.size > 1) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.home_alert_more, alerts.size - 1),
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppTheme.weather.onCard,
                            ),
                        )
                    }
                }
            }

            AlertHeader(headerPushPx = headerPushPx, headerAlpha = headerAlpha)
        }
    }
}

@Composable
private fun DangerLevelChip(
    color: androidx.compose.ui.graphics.Color,
    label: String,
    code: Int,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(start = 6.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(50))
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = code.toString(),
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.Black,
                ),
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = label.uppercase(Locale.getDefault()),
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.Black,
                letterSpacing = 0.6.sp,
            ),
        )
    }
}

@Composable
private fun AlertHeader(headerPushPx: Float, headerAlpha: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = headerPushPx }
            .background(AppTheme.weather.cardBackground),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .alpha(headerAlpha)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 12.dp,
                ),
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = AppTheme.weather.onCardMuted,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(R.string.home_alert_section_title),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTheme.weather.onCardMuted,
                    letterSpacing = 0.5.sp,
                ),
            )
        }
        HorizontalDivider(
            color = AppTheme.weather.divider,
            thickness = 0.5.dp,
            modifier = Modifier.alpha(headerAlpha),
        )
    }
}

private fun formatStartTime(iso: String): String {
    val fmt = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.getDefault())
    return runCatching {
        Instant.parse(iso).atZone(ZoneId.systemDefault()).format(fmt)
    }.getOrDefault(iso)
}
