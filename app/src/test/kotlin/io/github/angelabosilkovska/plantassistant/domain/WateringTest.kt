package io.github.angelabosilkovska.plantassistant.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class WateringTest {

    private val today = LocalDate.of(2027, 1, 2)

    private fun status(wateredDaysAgo: Long, intervalDays: Int): WateringStatus =
        wateringStatus(dueDate(today.minusDays(wateredDaysAgo), intervalDays, today), today)

    @Test
    fun `a plant becomes late the day after it was due`() {
        assertEquals(WateringStatus.Upcoming(1), status(wateredDaysAgo = 6, intervalDays = 7))
        assertEquals(WateringStatus.DueToday, status(wateredDaysAgo = 7, intervalDays = 7))
        assertEquals(WateringStatus.Late(1), status(wateredDaysAgo = 8, intervalDays = 7))
    }

    @Test
    fun `days are counted across a month and a leap day`() {
        val dueOn = dueDate(LocalDate.of(2028, 2, 25), intervalDays = 3, today = LocalDate.of(2028, 3, 2))
        assertEquals(LocalDate.of(2028, 2, 28), dueOn)
        assertEquals(WateringStatus.Late(3), wateringStatus(dueOn, LocalDate.of(2028, 3, 2)))
    }

    @Test
    fun `a plant that was never watered is due today`() {
        assertEquals(WateringStatus.DueToday, wateringStatus(dueDate(null, 7, today), today))
    }

    @Test
    fun `history compares each watering with the one before, newest first`() {
        val first = LocalDate.of(2027, 1, 1)
        val early = first.plusDays(5)
        val late = early.plusDays(9)
        assertEquals(
            listOf(WateringRecord(late, 2), WateringRecord(early, 0), WateringRecord(first, null)),
            wateringHistory(listOf(early, first, late), intervalDays = 7),
        )
    }
}
