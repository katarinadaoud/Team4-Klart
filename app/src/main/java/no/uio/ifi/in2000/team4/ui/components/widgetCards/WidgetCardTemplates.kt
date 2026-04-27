package no.uio.ifi.in2000.team4.ui.components.widgetCards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.utils.formatting.toTimeHourMinuteString
import java.time.Instant

@Composable
fun WidgetCardTemplate(
    title: String,
    modifier: Modifier = Modifier,
    updatedAt: Instant? = null,
    action: @Composable (RowScope.() -> Unit)? = null,   // Optional: Used if the widget should open a drawer.
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            WidgetCardTitle(
                title = title,
                action = action,
            )
            Spacer(Modifier.height(12.dp))
            content()

            updatedAt?.let {
                Spacer(Modifier.height(8.dp))
                WidgetCardUpdatedAt(updatedAt = updatedAt)
            }
        }
    }
}

@Composable
fun WidgetCardAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(text)
    }
}

@Composable
fun WidgetCardTitle(
    title: String,
    action: @Composable (RowScope.() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(end = 8.dp),
        )
        action?.invoke(this)
    }
}

@Composable
fun WidgetCardUpdatedAt(
    updatedAt: Instant,
    modifier: Modifier = Modifier
) {
    Text(
        text = stringResource(R.string.last_updated, updatedAt.toTimeHourMinuteString()),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )

}

@Composable
fun WidgetErrorContent(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}