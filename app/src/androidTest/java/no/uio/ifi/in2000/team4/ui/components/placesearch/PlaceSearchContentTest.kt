package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.geometry.LatLng

@RunWith(AndroidJUnit4::class)
class PlaceSearchContentTest {
    @get:Rule
    val rule = createComposeRule()


    @Test
    fun content_updatesTerm() {
        var term = ""

        rule.setContent {
            PlaceSearchContent(
                state = PlaceSearchState(),
                onTermChange = { term = it }
            )
        }

        rule.onNodeWithTag("input").performTextInput("test")
        assert(term == "test")
    }

    @Test
    fun content_showsFetchingIndicator() {
        rule.setContent {
            PlaceSearchContent(
                state = PlaceSearchState(isFetching = true),
            )
        }

        rule.onNodeWithTag("fetching_indicator").assertExists()
    }

    @Test
    fun content_showsResults() {
        val place =
            { name: String -> Place(type = "", name = name, coordinates = LatLng(0.0, 0.0)) }

        rule.setContent {
            PlaceSearchContent(
                state = PlaceSearchState(
                    results = QueryState.Success(
                        listOf(
                            place("test1"),
                            place("test2")
                        )
                    )
                )
            )
        }

        rule.onNodeWithTag("result_0").assertExists()
        rule.onNodeWithTag("result_1").assertExists()
    }

    @Test
    fun content_showsError() {
        rule.setContent {
            PlaceSearchContent(
                state = PlaceSearchState(
                    results = QueryState.Error(Exception("Test Error"))
                )
            )
        }

        rule.onNodeWithTag("error").assertExists()
    }
}