package io.github.angelabosilkovska.plantassistant.tools

import io.github.angelabosilkovska.plantassistant.data.TEST_TODAY
import io.github.angelabosilkovska.plantassistant.data.testDatabase
import io.github.angelabosilkovska.plantassistant.data.testRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.int
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlantToolsTest {

    private val database = testDatabase()
    private val repository = database.testRepository()
    private val tools = PlantTools(repository) { TEST_TODAY }
    private val noArgs = JsonObject(emptyMap())

    @After
    fun close() = database.close()

    private suspend fun latePlants(): List<Pair<String, Int>> {
        val result = tools.call("get_late_plants", noArgs) as ToolResult.Success
        return result.value.jsonObject.getValue("latePlants").jsonArray.map {
            it.jsonObject.getValue("name").jsonPrimitive.content to it.jsonObject.getValue("daysLate").jsonPrimitive.int
        }
    }

    @Test
    fun `late plants come latest first, and plants on schedule are left out`() = runTest {
        assertEquals(listOf("Basil Rathbone" to 3, "Fernando" to 1), latePlants())
    }

    @Test
    fun `a plant that was just watered is no longer late`() = runTest {
        repository.waterToday(repository.plants.first().first { it.name == "Basil Rathbone" }.id)
        assertEquals(listOf("Fernando" to 1), latePlants())
    }

    @Test
    fun `a tool the app does not have is refused`() = runTest {
        val result = tools.call("delete_everything", noArgs) as ToolResult.Failure
        assertEquals("unknown_tool", result.code)
    }
}
