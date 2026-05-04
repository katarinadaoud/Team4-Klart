package no.uio.ifi.in2000.team4.data.textforecast

import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.TextForecastDataSourceMock
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.Timespan
import no.uio.ifi.in2000.team4.data.weather.repository.UIO_GPT_DayTextForecastRepository
import org.junit.Test
import java.time.Instant
import kotlin.test.DefaultAsserter.assertEquals

class TextForecastTest {
    val mockDatasource = TextForecastDataSourceMock()
    val repository = UIO_GPT_DayTextForecastRepository(mockDatasource)
    val referenceTime = "2026-05-03T13:44:00Z"

    @Test
    fun textForecast_forecastForOslo() = runTest {
        val oslo = Coordinates(latitude = 59.91, longitude = 10.75)

        val result = repository.getForecastForNext24Hours(
            location = oslo,
            referenceTime = Instant.parse(referenceTime)
        )

        val textForecastOslo = TextForecast(
            title = "Værvarsel for Østlandet",
            text = "For i dag: Dreining til sørlig bris. For det meste skyet, nord for Hamar delvis skyet. I kveld lokal tåke nær Oslofjorden. Oppholdsvær.\n\n" +
                    "Fra i morgen: Vestlig bris, frisk bris utsatte steder. Lettskyet oppholdsvær, om ettermiddag noe mer skyet og kan hende spredte regnbyger.",
            valid = Timespan("N/A", "N/A")
        )

        val expectedText = textForecastOslo.text.replace("\r", "").trim()
        val actualText = result[0].text.replace("\r", "").trim()

        assertEquals("Expected number of text forecast(s)", 1, result.size)
        assertEquals(
            "First forecast title not as expected",
            textForecastOslo.title,
            result[0].title
        )
        assertEquals("First forecast text not as expected", expectedText, actualText)
    }

    @Test
    fun textForecast_forecastForHammerfest() = runTest {
        val hammerfest = Coordinates(latitude = 70.6738, longitude = 23.6686)

        val result = repository.getForecastForNext24Hours(
            location = hammerfest,
            referenceTime = Instant.parse(referenceTime)
        )

        val textForecastHammerfest = TextForecast(
            title = "Værvarsel for Finnmark",
            text = "For i dag: Vestlig stiv til sterk kuling utsatte steder, vest for Nordkapp sørvestlig liten kuling utsatte steder. Sludd- og snøbyger, på Vidda og i sørøst få byger.\n\n" +
                    "Fra i morgen: Natt til mandag vestlig liten kuling på kysten i øst, ellers sørlig og østlig frisk bris utsatte steder. Først på dagen mest pent vær, litt snø eller sludd lengst i vest. Etter hvert tilskyende fra sør og lett regn.",
            valid = Timespan("N/A", "N/A")
        )

        val expectedText = textForecastHammerfest.text.replace("\r", "").trim()
        val actualText = result[0].text.replace("\r", "").trim()

        assertEquals("Expected number of text forecast(s)", 1, result.size)
        assertEquals(
            "First forecast title not as expected",
            textForecastHammerfest.title,
            result[0].title
        )
        assertEquals("First forecast text not as expected", expectedText, actualText)
    }

    @Test
    fun textForecast_forecastForHovden() = runTest {
        val hovden = Coordinates(latitude = 59.56031, longitude = 7.35673)

        val result = repository.getForecastForNext24Hours(
            location = hovden,
            referenceTime = Instant.parse(referenceTime)
        )

        val textForecastHovden = TextForecast(
            title = "Værvarsel for Agder",
            text = "For i dag: Skiftende bris, på kysten vest for Lindesnes nordvest periodevis frisk bris. For det meste skyet, men vest for Kristiansand periodevis lettere skydekke. Oppholdsvær.\n\n" +
                    "Fra i morgen: Vestlig frisk bris utsatte steder, på kysten vest for Oksøy liten kuling. For det meste lettskyet oppholdsvær.",
            valid = Timespan("N/A", "N/A")
        )

        val textForecastFjellet = TextForecast(
            title = "Værvarsel for Fjellet i Sør-Norge",
            text = "For i dag: Vestlig opp i vestlig frisk bris utsatte steder. Delvis skyet oppholdsvær.\n\n" +
                    "Fra i morgen: Vestlig liten kuling utsatte steder. Enkelte snøbyger, vesentlig i vest. Perioder med sol i øst.",
            valid = Timespan("N/A", "N/A")
        )

        val expectedTextHovden = textForecastHovden.text.replace("\r", "").trim()
        val actualTextHovden = result[0].text.replace("\r", "").trim()

        val expectedTextFjellet = textForecastFjellet.text.replace("\r", "").trim()
        val actualTextFjellet = result[1].text.replace("\r", "").trim()

        assertEquals("Expected number of text forecast(s)", 2, result.size)
        assertEquals(
            "First forecast title not as expected",
            textForecastHovden.title,
            result[0].title
        )
        assertEquals("First forecast text not as expected", expectedTextHovden, actualTextHovden)
        assertEquals(
            "Second forecast title not as expected",
            textForecastFjellet.title,
            result[1].title
        )
        assertEquals("Second forecast text not as expected", expectedTextFjellet, actualTextFjellet)
    }
}