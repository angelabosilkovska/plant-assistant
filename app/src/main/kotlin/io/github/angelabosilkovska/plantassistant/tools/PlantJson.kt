package io.github.angelabosilkovska.plantassistant.tools

import io.github.angelabosilkovska.plantassistant.domain.Plant
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import java.time.LocalDate
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** The plants as the model reads them. `daysLate` is 0 for a plant that is not late. */
fun plantsJson(today: LocalDate, plants: List<Plant>): JsonObject = buildJsonObject {
    put("today", today.toString())
    putJsonArray("plants") { plants.forEach { add(plantJson(it)) } }
}

private fun plantJson(plant: Plant): JsonObject = buildJsonObject {
    put("id", plant.id)
    put("name", plant.name)
    put("species", plant.species)
    put("waterEveryDays", plant.intervalDays)
    put("lastWatered", plant.lastWateredOn?.toString())
    put("nextWatering", plant.dueOn.toString())
    put("daysLate", (plant.status as? WateringStatus.Late)?.days ?: 0)
}
