package no.uio.ifi.in2000.team4.ui.data.repository

import kotlinx.coroutines.delay

data class Data(
    val message: String,
)

class TestRepository {
    companion object {
        var i = 0
    }

    suspend fun getData(): Data {
        delay(3000L)

        if(i > 1) {
            throw Exception("Failed to load weather data")
        }

        i++
        return Data(message="The weather in Oslo is sunny")
    }
}