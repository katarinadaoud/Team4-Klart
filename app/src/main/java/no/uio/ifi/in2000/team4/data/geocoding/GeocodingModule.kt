package no.uio.ifi.in2000.team4.data.geocoding

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GeocodingModule {
    @Binds
    abstract fun bindPhotonDatasource(
        impl: PhotonDatasource
    ): PhotonDatasourceInterface

    @Binds
    abstract fun bindGeocodingRepository(
        impl: GeocodingRepository
    ): GeocodingRepositoryInterface
}