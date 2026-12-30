package io.github.angelabosilkovska.plantassistant.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Where a plant stands today. */
sealed interface WateringStatus {
    data class Late(val days: Int) : WateringStatus
    data object DueToday : WateringStatus
    data class Upcoming(val inDays: Int) : WateringStatus
}

/** One past watering. [daysLate] is null for the first one, which has nothing to be late against. */
data class WateringRecord(val date: LocalDate, val daysLate: Int?)

/** A plant that was never watered is due today. */
fun dueDate(lastWateredOn: LocalDate?, intervalDays: Int, today: LocalDate): LocalDate =
    lastWateredOn?.plusDays(intervalDays.toLong()) ?: today

fun wateringStatus(dueOn: LocalDate, today: LocalDate): WateringStatus {
    val daysLeft = daysBetween(today, dueOn)
    return when {
        daysLeft < 0 -> WateringStatus.Late(-daysLeft)
        daysLeft == 0 -> WateringStatus.DueToday
        else -> WateringStatus.Upcoming(daysLeft)
    }
}

/** Compares each watering with the one before it. Returns the newest first. */
fun wateringHistory(dates: List<LocalDate>, intervalDays: Int): List<WateringRecord> {
    val oldestFirst = dates.sorted()
    return oldestFirst.mapIndexed { index, date ->
        val previous = oldestFirst.getOrNull(index - 1)
        val daysLate = previous?.let { daysBetween(dueDate(it, intervalDays, today = date), date).coerceAtLeast(0) }
        WateringRecord(date, daysLate)
    }.reversed()
}

private fun daysBetween(from: LocalDate, to: LocalDate): Int = ChronoUnit.DAYS.between(from, to).toInt()
