package no.uio.ifi.in2000.team4.ui.data.repository

import kotlinx.coroutines.delay

data class Data(
    val message: String,
)

class TestRepository {
    suspend fun getData(): Data {
        delay(2000L)
        return Data(message="Loaded from repository")
    }
}