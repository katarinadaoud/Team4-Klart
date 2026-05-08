package no.uio.ifi.in2000.team4.data.weather.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasourceImpl

@Module
@InstallIn(SingletonComponent::class)
interface DataSourceModule {

    @Binds
    fun bindWeatherDataSource(
        impl: WeatherDatasourceImpl
    ): WeatherDatasource
}