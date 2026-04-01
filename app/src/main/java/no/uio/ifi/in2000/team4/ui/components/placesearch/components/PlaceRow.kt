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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.geocoding.models.toAddress

@Composable
fun PlaceRow(
    modifier: Modifier = Modifier,
    place: Place,
    onClick: () -> Unit = {}

) {
    val address = place.toAddress()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp)
            .clickable {
                onClick()
            }
    ) {
        Text(
            address.line1,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(address.line2, color = MaterialTheme.colorScheme.secondary)
    }
}