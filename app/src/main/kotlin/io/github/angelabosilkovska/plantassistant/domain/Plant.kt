package io.github.angelabosilkovska.plantassistant.domain

import java.time.LocalDate

/** A plant as the screens and the assistant see it: what is stored, plus what follows from today's date. */
data class Plant(
    val id: Long,
    val name: String,
    val species: String,
    val intervalDays: Int,
    val lastWateredOn: LocalDate?,
    val dueOn: LocalDate,
    val status: WateringStatus,
)

data class PlantDetail(val plant: Plant, val history: List<WateringRecord>, val wateredToday: Boolean)
