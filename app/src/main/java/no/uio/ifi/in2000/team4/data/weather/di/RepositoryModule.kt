package no.uio.ifi.in2000.team4.data.weather.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import no.uio.ifi.in2000.team4.data.weather.repository.DayTextForecastRepository
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import no.uio.ifi.in2000.team4.data.weather.repository.SunriseRepository
import no.uio.ifi.in2000.team4.data.weather.repository.TextForecastRepository

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindTextForecastRepository(
        impl: DayTextForecastRepository
    ): TextForecastRepository

    @Binds
    fun bindSunriseRepo(
        impl: SunpositionRepository
    ): SunriseRepository
}