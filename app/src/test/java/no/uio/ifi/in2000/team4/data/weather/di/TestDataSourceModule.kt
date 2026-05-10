package no.uio.ifi.in2000.team4.data.weather.di

import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import no.uio.ifi.in2000.team4.data.weather.datasource.FakeWeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DataSourceModule::class]
)
interface TestDataSourceModule {
    @Binds
    fun bindFakeWeatherDataSource(
        fake: FakeWeatherDatasource
    ): WeatherDatasource
}