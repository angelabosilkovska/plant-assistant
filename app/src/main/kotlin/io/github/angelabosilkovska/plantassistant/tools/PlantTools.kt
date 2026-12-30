package io.github.angelabosilkovska.plantassistant.tools

import io.github.angelabosilkovska.plantassistant.data.DateProvider
import io.github.angelabosilkovska.plantassistant.data.PlantRepository
import io.github.angelabosilkovska.plantassistant.domain.PlantDetail
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** What a tool gives back: data for the model, or an error it can explain to the user. */
sealed interface ToolResult {
    data class Success(val value: JsonElement) : ToolResult
    data class Failure(val code: String, val message: String) : ToolResult
}

/**
 * The tools the model may call. A call comes from the model, so its name and arguments are untrusted input.
 *
 * Reading is free. The one tool that writes, `log_watering`, always asks the user first.
 */
class PlantTools @Inject constructor(
    private val repository: PlantRepository,
    private val dates: DateProvider,
    private val confirmation: WateringConfirmation,
) {

    suspend fun call(name: String, args: JsonObject): ToolResult = when (name) {
        "get_plants" -> getPlants()
        "get_late_plants" -> getLatePlants()
        "get_watering_history" -> withPlant(args, ::history)
        "log_watering" -> withPlant(args, ::logWatering)
        else -> ToolResult.Failure("unknown_tool", "The app has no tool with that name.")
    }

    // first() takes the current list and stops watching. The most urgent plants already come first.
    private suspend fun getPlants() =
        ToolResult.Success(plantsJson(dates.today(), repository.plants.first()))

    private suspend fun getLatePlants() =
        ToolResult.Success(plantsJson(dates.today(), repository.plants.first().filter { it.status is WateringStatus.Late }))

    /** Checks `plantId` before [tool] runs: it must be a whole number, and one of our plants. */
    private suspend fun withPlant(args: JsonObject, tool: suspend (PlantDetail) -> ToolResult): ToolResult {
        // longOrNull also reads "3", since some models send numbers as text.
        val plantId = (args["plantId"] as? JsonPrimitive)?.longOrNull
            ?: return ToolResult.Failure("invalid_arguments", "plantId must be a whole number, the id from get_plants.")
        val detail = repository.plantDetail(plantId).first()
            ?: return ToolResult.Failure("unknown_plant", "No plant has that id. Call get_plants for the ids.")
        return tool(detail)
    }

    private fun history(detail: PlantDetail): ToolResult = ToolResult.Success(
        buildJsonObject {
            put("name", detail.plant.name)
            put("waterEveryDays", detail.plant.intervalDays)
            putJsonArray("waterings") {
                detail.history.take(MAX_HISTORY).forEach { record ->
                    addJsonObject {
                        put("date", record.date.toString())
                        put("daysLate", record.daysLate)
                    }
                }
            }
        },
    )

    private suspend fun logWatering(detail: PlantDetail): ToolResult {
        val plant = detail.plant
        val status = when {
            detail.wateredToday -> "already_logged_today"
            !confirmation.ask(plant) -> "declined_by_user"
            // The user may have logged it another way while the question was open.
            repository.waterToday(plant.id) -> "logged"
            else -> "already_logged_today"
        }
        return ToolResult.Success(
            buildJsonObject {
                put("name", plant.name)
                put("status", status)
            },
        )
    }

    private companion object {
        const val MAX_HISTORY = 30
    }
}
