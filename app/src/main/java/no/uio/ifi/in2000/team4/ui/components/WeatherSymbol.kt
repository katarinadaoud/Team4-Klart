package no.uio.ifi.in2000.team4.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode

@Composable
fun WeatherSymbol(modifier: Modifier = Modifier, symbol: WeatherSymbolCode) {
    Image(
        modifier = modifier,
        painter = painterResource(symbol.iconRes()),
        contentDescription = stringResource(symbol.displayNameRes())
    )
}