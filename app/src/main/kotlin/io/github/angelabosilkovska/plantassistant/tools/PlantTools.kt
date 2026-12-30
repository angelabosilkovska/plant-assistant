package io.github.angelabosilkovska.plantassistant.tools

import java.time.LocalDate
import java.time.temporal.ChronoUnit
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

/**
 * The tools the model may call. A call comes from the model, so its name and arguments are untrusted input.
 *
 * Phase 1 uses fixed sample plants, to prove that an answer can come from Kotlin. Room replaces them in Phase 2.
 */
class PlantTools(private val today: () -> LocalDate = LocalDate::now) {

    // No tool takes arguments yet, so `args` is not read. The first one that does must validate them here.
    @Suppress("UNUSED_PARAMETER")
    suspend fun call(name: String, args: JsonObject): ToolResult = when (name) {
        "get_late_plants" -> ToolResult.Success(latePlants())
        else -> ToolResult.Failure("unknown_tool", "The app has no tool with that name.")
    }

    private fun latePlants(): JsonObject {
        val today = today()
        val late = samplePlants(today)
            .map { it to it.daysLate(today) }
            .filter { (_, daysLate) -> daysLate > 0 }
            .sortedByDescending { (_, daysLate) -> daysLate }
        return buildJsonObject {
            put("today", today.toString())
            putJsonArray("latePlants") {
                late.forEach { (plant, daysLate) ->
                    addJsonObject {
                        put("name", plant.name)
                        put("lastWatered", plant.lastWatered.toString())
                        put("daysLate", daysLate)
                    }
                }
            }
        }
    }

    private data class SamplePlant(val name: String, val lastWatered: LocalDate, val intervalDays: Long) {
        fun daysLate(today: LocalDate): Long = ChronoUnit.DAYS.between(lastWatered.plusDays(intervalDays), today)
    }

    // Unusual names, so an answer that contains them can only have come from this file.
    private fun samplePlants(today: LocalDate) = listOf(
        SamplePlant("Basil Rathbone", lastWatered = today.minusDays(5), intervalDays = 2),
        SamplePlant("Fernando", lastWatered = today.minusDays(4), intervalDays = 3),
        SamplePlant("Spike", lastWatered = today.minusDays(6), intervalDays = 21),
    )
}
