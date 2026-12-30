package io.github.angelabosilkovska.plantassistant.tools

import io.github.angelabosilkovska.plantassistant.data.TEST_TODAY
import io.github.angelabosilkovska.plantassistant.data.testDatabase
import io.github.angelabosilkovska.plantassistant.data.testRepository
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val BASIL = 1L

@RunWith(RobolectricTestRunner::class)
class PlantToolsTest {

    private val database = testDatabase()
    private val repository = database.testRepository()
    private val confirmation = WateringConfirmation()
    private val tools = PlantTools(repository, { TEST_TODAY }, confirmation)

    @After
    fun close() = database.close()

    private suspend fun call(name: String, args: String = "{}"): ToolResult =
        tools.call(name, Json.parseToJsonElement(args).jsonObject)

    private fun ToolResult.json(): JsonObject = (this as ToolResult.Success).value.jsonObject
    private fun JsonObject.text(key: String): String = getValue(key).jsonPrimitive.content
    private fun JsonObject.list(key: String): List<JsonObject> = getValue(key).jsonArray.map { it.jsonObject }

    private suspend fun nextQuestion(): WateringQuestion = confirmation.question.filterNotNull().first()
    private suspend fun basil() = repository.plantDetail(BASIL).first()!!

    @Test
    fun `get_plants lists every plant with its id`() = runTest {
        val plants = call("get_plants").json().list("plants")
        assertEquals(8, plants.size)
        assertEquals("Basil Rathbone", plants.first().text("name"))
        assertEquals("1", plants.first().text("id"))
    }

    @Test
    fun `get_late_plants leaves out plants on schedule, and the latest comes first`() = runTest {
        val late = call("get_late_plants").json().list("plants")
        assertEquals(
            listOf("Basil Rathbone" to 3, "Fernando" to 1),
            late.map { it.text("name") to it.getValue("daysLate").jsonPrimitive.int },
        )
    }

    @Test
    fun `get_watering_history is newest first`() = runTest {
        val history = call("get_watering_history", """{"plantId":1}""").json()
        assertEquals("Basil Rathbone", history.text("name"))
        assertEquals(TEST_TODAY.minusDays(5).toString(), history.list("waterings").first().text("date"))
    }

    @Test
    fun `a bad plant id is refused, and nobody is asked`() = runTest {
        val bad = listOf("{}", """{"plantId":null}""", """{"plantId":1.5}""", """{"plantId":"basil"}""", """{"plantId":[1]}""")
        for (tool in listOf("get_watering_history", "log_watering")) {
            bad.forEach { assertEquals(it, "invalid_arguments", (call(tool, it) as ToolResult.Failure).code) }
            assertEquals("unknown_plant", (call(tool, """{"plantId":999}""") as ToolResult.Failure).code)
        }
        assertNull(confirmation.question.value)
    }

    @Test
    fun `log_watering writes only after the user confirms`() = runTest {
        val result = async { call("log_watering", """{"plantId":1}""") }
        val question = nextQuestion()
        assertEquals("Basil Rathbone", question.plant.name)
        assertEquals(WateringStatus.Late(3), basil().plant.status)

        question.answer(true)
        assertEquals("logged", result.await().json().text("status"))
        assertEquals(WateringStatus.Upcoming(2), basil().plant.status)
    }

    @Test
    fun `log_watering changes nothing when the user declines`() = runTest {
        val result = async { call("log_watering", """{"plantId":1}""") }
        nextQuestion().answer(false)
        assertEquals("declined_by_user", result.await().json().text("status"))
        assertEquals(WateringStatus.Late(3), basil().plant.status)
    }

    @Test
    fun `log_watering does not ask again for a plant watered today`() = runTest {
        repository.waterToday(BASIL)
        assertEquals("already_logged_today", call("log_watering", """{"plantId":1}""").json().text("status"))
    }

    @Test
    fun `cancelling a call takes its question off the screen`() = runTest {
        val call = launch { call("log_watering", """{"plantId":1}""") }
        nextQuestion()
        call.cancel()
        call.join()
        assertNull(confirmation.question.value)
        assertEquals(WateringStatus.Late(3), basil().plant.status)
    }

    @Test
    fun `two waterings are asked one at a time`() = runTest {
        val first = async { call("log_watering", """{"plantId":1}""") }
        val firstQuestion = nextQuestion()
        val second = async { call("log_watering", """{"plantId":2}""") }
        firstQuestion.answer(true)
        first.await()

        val secondQuestion = nextQuestion()
        assertEquals("Fernando", secondQuestion.plant.name)
        secondQuestion.answer(false)
        assertEquals("declined_by_user", second.await().json().text("status"))
    }

    @Test
    fun `a tool the app does not have is refused`() = runTest {
        assertEquals("unknown_tool", (call("delete_everything") as ToolResult.Failure).code)
    }
}
