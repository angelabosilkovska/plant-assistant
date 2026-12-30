package io.github.angelabosilkovska.plantassistant.data

import io.github.angelabosilkovska.plantassistant.domain.Plant
import io.github.angelabosilkovska.plantassistant.domain.PlantDetail
import io.github.angelabosilkovska.plantassistant.domain.dueDate
import io.github.angelabosilkovska.plantassistant.domain.wateringHistory
import io.github.angelabosilkovska.plantassistant.domain.wateringStatus
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Today's date in the phone's time zone. Tests replace it with a fixed day. */
fun interface DateProvider {
    fun today(): LocalDate
}

/** The one source of plants for both the screens and the assistant, so they cannot disagree on what is late. */
class PlantRepository @Inject constructor(private val dao: PlantDao, private val dates: DateProvider) {

    /** All plants, the most urgent first. */
    val plants: Flow<List<Plant>> = dao.observePlants().map { rows ->
        val today = dates.today()
        rows.map { it.toPlant(today) }.sortedWith(compareBy({ it.dueOn }, { it.name }))
    }

    /** One plant with its history, or null when there is no plant with that id. */
    fun plantDetail(plantId: Long): Flow<PlantDetail?> =
        combine(plants, dao.observeWaterings(plantId)) { plants, waterings ->
            plants.find { it.id == plantId }?.let { plant ->
                PlantDetail(
                    plant = plant,
                    history = wateringHistory(waterings, plant.intervalDays),
                    wateredToday = dates.today() in waterings,
                )
            }
        }

    /** Returns false when the plant was already watered today, and changes nothing. */
    suspend fun waterToday(plantId: Long): Boolean =
        dao.insertWatering(WateringEntity(plantId, dates.today())) != -1L

    private fun PlantWithLastWatering.toPlant(today: LocalDate): Plant {
        val dueOn = dueDate(lastWateredOn, intervalDays, today)
        return Plant(id, name, species, intervalDays, lastWateredOn, dueOn, wateringStatus(dueOn, today))
    }
}
