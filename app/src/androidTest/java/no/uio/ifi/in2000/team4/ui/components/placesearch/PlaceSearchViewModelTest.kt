package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.GeocodingRepositoryInterface
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceSearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun viewModel_noSearchOnEmptyTerm() {
        val viewModel = PlaceSearchModalViewModel(FakeGeocodingRepository())

        viewModel.updateTerm("")

        val results = viewModel.state.value.results
        assert(results is QueryState.Success && results.data.isEmpty())
    }

    @Test
    fun viewModel_searchOnNonEmptyTerm() {
        val viewModel = PlaceSearchModalViewModel(FakeGeocodingRepository())

        viewModel.updateTerm("test")

        val results = viewModel.state.value.results
        assert(results is QueryState.Success && results.data.find { it.name == "test1" } != null)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun viewModel_handlesThrows() = runTest {
        val viewModel = PlaceSearchModalViewModel(FakeGeocodingRepository())

        viewModel.updateTerm("whoville")
        advanceUntilIdle()

        val results = viewModel.state.value.results
        assert(results is QueryState.Error)
    }
}

class FakeGeocodingRepository : GeocodingRepositoryInterface {
    val place =
        { name: String -> Place(type = "", name = name, coordinates = Coordinates(0.0, 0.0)) }

    override suspend fun searchLocations(location: String): List<Place> {
        if (location == "whoville") {
            throw Exception("Test")
        }

        return listOf(
            place("test1"),
            place("test2")
        )
    }

    override suspend fun reverseGeocode(location: Coordinates): Place? {
        throw Exception("Not implemented")
    }
}

// https://developer.android.com/kotlin/coroutines/test#injecting-test-dispatchers
class MainDispatcherRule @OptIn(ExperimentalCoroutinesApi::class) constructor(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}