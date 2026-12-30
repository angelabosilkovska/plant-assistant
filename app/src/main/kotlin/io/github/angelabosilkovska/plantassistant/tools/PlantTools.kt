package io.github.angelabosilkovska.plantassistant.tools

import io.github.angelabosilkovska.plantassistant.data.DateProvider
import io.github.angelabosilkovska.plantassistant.data.PlantRepository
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** What a tool gives back: data for the model, or an error it can explain to the user. */
sealed interface ToolResult {
    data class Success(val value: JsonElement) : ToolResult
    data class Failure(val code: String, val message: String) : ToolResult
}

/** The tools the model may call. A call comes from the model, so its name and arguments are untrusted input. */
class PlantTools @Inject constructor(private val repository: PlantRepository, private val dates: DateProvider) {

    // No tool takes arguments yet, so `args` is not read. The first one that does must validate them here.
    @Suppress("UNUSED_PARAMETER")
    suspend fun call(name: String, args: JsonObject): ToolResult = when (name) {
        "get_late_plants" -> ToolResult.Success(latePlants())
        else -> ToolResult.Failure("unknown_tool", "The app has no tool with that name.")
    }

    private suspend fun latePlants(): JsonObject {
        // first() takes the current list and stops watching. The latest plants already come first.
        val plants = repository.plants.first()
        return buildJsonObject {
            put("today", dates.today().toString())
            putJsonArray("latePlants") {
                plants.forEach { plant ->
                    val status = plant.status
                    if (status is WateringStatus.Late) {
                        addJsonObject {
                            put("name", plant.name)
                            put("species", plant.species)
                            put("lastWatered", plant.lastWateredOn.toString())
                            put("daysLate", status.days)
                        }
                    }
                }
            }
        }
    }
}
