package no.uio.ifi.in2000.team4.ui.components.placesearch

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceSearchTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun modal_notVisibleInitially() {
        rule.setContent {
            PlaceSearchModal(
                expanded = false
            )
        }

        rule.onNodeWithTag("modal").assertDoesNotExist()
    }

    @Test
    fun modal_canBeExpanded() {
        rule.setContent {
            PlaceSearchModal(
                expanded = true
            )
        }

        rule.onNodeWithTag("modal").assertExists()
    }

    @Test
    fun modal_firesOnDismissRequest() {
        var called = false

        rule.setContent {
            PlaceSearchModal(
                expanded = true,
                onDismissRequest = { called = true }
            )
        }

        rule.onNodeWithTag("close").performClick()
        rule.waitForIdle()
        
        assert(called)
    }
}