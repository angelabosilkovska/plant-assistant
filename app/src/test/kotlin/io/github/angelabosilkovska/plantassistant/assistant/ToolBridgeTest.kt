package io.github.angelabosilkovska.plantassistant.assistant

import io.github.angelabosilkovska.plantassistant.data.TEST_TODAY
import io.github.angelabosilkovska.plantassistant.data.testDatabase
import io.github.angelabosilkovska.plantassistant.data.testRepository
import io.github.angelabosilkovska.plantassistant.tools.PlantTools
import io.github.angelabosilkovska.plantassistant.tools.WateringConfirmation
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val LOG_WATERING = """{"type":"call","id":"a","tool":"log_watering","args":{"plantId":1}}"""

@RunWith(RobolectricTestRunner::class)
class ToolBridgeTest {

    private val database = testDatabase()
    private val confirmation = WateringConfirmation()
    private val tools = PlantTools(database.testRepository(), { TEST_TODAY }, confirmation)

    @After
    fun close() = database.close()

    @Test
    fun `a call gets a reply with its id`() = runTest {
        val reply = CompletableDeferred<String>()
        ToolBridge(tools, this).receive("""{"type":"call","id":"a","tool":"get_plants"}""") { reply.complete(it) }
        assertTrue(reply.await().startsWith("""{"id":"a","ok":true"""))
    }

    @Test
    fun `cancel closes the question and sends no reply`() = runTest {
        val bridge = ToolBridge(tools, this)
        bridge.receive(LOG_WATERING) { error("No reply expected") }
        confirmation.question.filterNotNull().first()

        bridge.receive("""{"type":"cancel","id":"a"}""") { error("No reply expected") }
        confirmation.question.first { it == null }
    }

    @Test
    fun `a page that goes away takes its question with it`() = runTest {
        val bridge = ToolBridge(tools, this)
        bridge.receive(LOG_WATERING) { error("No reply expected") }
        confirmation.question.filterNotNull().first()

        bridge.cancelAll()
        assertNull(confirmation.question.first { it == null })
    }

    @Test
    fun `a tool that crashes becomes an error reply`() = runTest {
        val brokenTools = PlantTools(database.testRepository(), { error("No date") }, confirmation)
        val reply = CompletableDeferred<String>()
        ToolBridge(brokenTools, this).receive("""{"type":"call","id":"a","tool":"get_plants"}""") { reply.complete(it) }
        assertTrue(reply.await().contains("internal_error"))
    }
}
