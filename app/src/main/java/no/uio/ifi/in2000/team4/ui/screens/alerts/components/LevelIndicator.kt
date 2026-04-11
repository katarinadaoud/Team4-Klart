package no.uio.ifi.in2000.team4.ui.screens.alerts.components

import android.R.attr.contentDescription
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import no.uio.ifi.in2000.team4.data.alerts.models.AwarenessLevel

@Composable
fun LevelIndicator(level: AwarenessLevel) {
    val levelLabel = stringResource(level.labelRes)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(level.color.toColorInt()))
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .semantics {
                contentDescription = "${level.code} - $levelLabel"
            }
    ) {
        Text(
            level.code.toString(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}