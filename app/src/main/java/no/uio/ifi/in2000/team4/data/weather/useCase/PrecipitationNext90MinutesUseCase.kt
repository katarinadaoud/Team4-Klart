package no.uio.ifi.in2000.team4.data.weather.useCase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import no.uio.ifi.in2000.team4.data.weather.model.NowcastPrecipitation
import no.uio.ifi.in2000.team4.data.weather.repository.ForecastRepository
import javax.inject.Inject

class PrecipitationNext90MinutesUseCase @Inject constructor(
    private val forecastRepository: ForecastRepository
) {
    operator fun invoke(): Flow<List<NowcastPrecipitation>> {
        return forecastRepository.nowcastFlow.map { nowcast ->
            nowcast?.precipitationNext90Minutes.orEmpty()
        }
    }
}