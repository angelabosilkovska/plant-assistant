package io.github.angelabosilkovska.plantassistant.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import io.github.angelabosilkovska.plantassistant.data.testDatabase
import io.github.angelabosilkovska.plantassistant.data.testRepository
import io.github.angelabosilkovska.plantassistant.link.WaterLinkDialog
import io.github.angelabosilkovska.plantassistant.ui.detail.PlantDetailScreen
import io.github.angelabosilkovska.plantassistant.ui.detail.PlantDetailViewModel
import io.github.angelabosilkovska.plantassistant.ui.list.PlantListContent
import io.github.angelabosilkovska.plantassistant.ui.list.PlantListScreen
import io.github.angelabosilkovska.plantassistant.ui.list.PlantListViewModel
import io.github.angelabosilkovska.plantassistant.ui.theme.PlantTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The real screens, ViewModels and database together. Only the date is fixed. */
@RunWith(RobolectricTestRunner::class)
class ScreensTest {

    @get:Rule
    val compose = createComposeRule()

    private val database = testDatabase()
    private val repository = database.testRepository()

    @After
    fun close() = database.close()

    /** Room answers on its own thread, so the test waits for the text to appear. */
    private fun waitForText(text: String) = compose.waitUntil(timeoutMillis = 5_000) {
        compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun `the list shows how late a plant is, and a tap opens that plant`() {
        var openedId: Long? = null
        val viewModel = PlantListViewModel(repository)
        compose.setContent { PlantTheme { PlantListScreen({ openedId = it }, onAskClick = {}, viewModel) } }
        waitForText("Fernando")
        compose.onNodeWithText("3 days late").assertIsDisplayed()
        compose.onNodeWithText("Fernando").performClick()
        assertEquals(2L, openedId)
    }

    @Test
    fun `the assistant button has a label for TalkBack`() {
        var opened = false
        compose.setContent { PlantTheme { PlantListContent(emptyList(), onPlantClick = {}, onAskClick = { opened = true }) } }
        compose.onNodeWithContentDescription("Ask the assistant").performClick()
        assertTrue(opened)
    }

    @Test
    fun `a link asks first, and closing the question records nothing`() {
        var closed = false
        val basil = runBlocking { repository.plantDetail(1).first() }
        compose.setContent {
            PlantTheme { WaterLinkDialog(basil, onConfirm = { error("Not confirmed") }, onDismiss = { closed = true }) }
        }
        compose.onNodeWithText("Did you water Basil Rathbone?").assertIsDisplayed()
        compose.onNodeWithText("No").performClick()
        assertTrue(closed)
    }

    @Test
    fun `a link to an unknown plant says so`() {
        compose.setContent { PlantTheme { WaterLinkDialog(null, onConfirm = { error("No plant") }, onDismiss = {}) } }
        compose.onNodeWithText("This link does not match any of your plants.").assertIsDisplayed()
    }

    @Test
    fun `marking a plant as watered updates the screen by itself`() {
        val viewModel = PlantDetailViewModel(SavedStateHandle(mapOf("plantId" to 1L)), repository)
        compose.setContent { PlantTheme { PlantDetailScreen(onBack = {}, viewModel) } }

        waitForText("Basil Rathbone")
        compose.onNodeWithText("Mark as watered today").assertIsEnabled().performClick()

        waitForText("Watered today")
        compose.onNodeWithText("Watered today").assertIsNotEnabled()
        compose.onNodeWithText("In 2 days").assertIsDisplayed()
    }
}
