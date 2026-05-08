package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.geocoding.models.Place
import no.uio.ifi.in2000.team4.data.query.QueryState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceSearchContentTest {
    @get:Rule
    val rule = createComposeRule()

    val place =
        { name: String -> Place(type = "", name = name, coordinates = Coordinates(0.0, 0.0)) }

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

    @Test
    fun content_firesOnPlaceSelect() {
        var selectedPlace: Place? = null

        rule.setContent {
            PlaceSearchContent(
                state = PlaceSearchState(
                    results = QueryState.Success(
                        listOf(
                            place("test1"),
                            place("test2")
                        )
                    )
                ),
                onPlaceSelect = {
                    selectedPlace = it
                }
            )
        }

        rule.onNodeWithTag("result_0").performClick()

        assert(selectedPlace != null)
        assert(selectedPlace!!.name == "test1")
    }
}