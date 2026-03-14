package no.uio.ifi.in2000.team4.ui.data.repository

import kotlinx.coroutines.delay

data class Data(
    val message: String,
)

class TestRepository {
    suspend fun getData(): Data {
        delay(1000L)

//        throw Exception("Failed to load data from repository")
        return Data(message="The weather in Oslo is sunny")
    }
}