package no.uio.ifi.in2000.team4.ui.components.placesearch.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.geocoding.models.toAddress
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
fun PlaceRow(
    modifier: Modifier = Modifier,
    place: Place,
    shape: Shape = RoundedCornerShape(20.dp),
    onClick: () -> Unit = {}

) {
    val address = place.toAddress()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppTheme.weather.cardBackground.copy(alpha = 0.35f))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            address.line1,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyLarge,
            color = AppTheme.weather.onCard,
        )
        Text(
            address.line2,
            color = AppTheme.weather.onCardMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}