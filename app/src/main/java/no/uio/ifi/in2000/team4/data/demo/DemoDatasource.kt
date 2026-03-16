package no.uio.ifi.in2000.team4.data.demo

import kotlinx.coroutines.delay
import no.uio.ifi.in2000.team4.data.demo.models.dtos.DemoResponseDto

class DemoDatasource {
    // This is where you would fetch data from the API and return it as a DTO
    // For simplicity we just return a DemoResponseDto directly here and sleep
    // to simulate network latency.
    suspend fun getCurrentWeather(): DemoResponseDto {
        delay(2000L)
        return DemoResponseDto(locationName = "Oslo", temperatureInC = 21)
    }
}