package io.github.angelabosilkovska.plantassistant.tools

import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Test

class PlantToolsTest {

    private val tools = PlantTools(today = { LocalDate.of(2027, 1, 2) })
    private val noArgs = JsonObject(emptyMap())

    @Test
    fun `late plants come latest first, and plants on schedule are left out`() = runBlocking {
        val result = tools.call("get_late_plants", noArgs) as ToolResult.Success
        val late = result.value.jsonObject.getValue("latePlants").jsonArray.map {
            it.jsonObject.getValue("name").jsonPrimitive.content to it.jsonObject.getValue("daysLate").jsonPrimitive.long
        }
        assertEquals(listOf("Basil Rathbone" to 3L, "Fernando" to 1L), late)
    }

    @Test
    fun `a tool the app does not have is refused`() = runBlocking {
        val result = tools.call("delete_everything", noArgs) as ToolResult.Failure
        assertEquals("unknown_tool", result.code)
    }
}
