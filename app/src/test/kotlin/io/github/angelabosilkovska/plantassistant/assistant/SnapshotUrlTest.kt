package io.github.angelabosilkovska.plantassistant.assistant

import io.github.angelabosilkovska.plantassistant.domain.Plant
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import java.time.LocalDate
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapshotUrlTest {

    private val today = LocalDate.of(2027, 1, 2)

    private fun plant(id: Long) =
        Plant(id, "Žižu", "Fern", 3, today.minusDays(4), today.minusDays(1), WateringStatus.Late(1))

    @Test
    fun `the plants travel after the hash, where a server never sees them`() {
        val (page, plants) = snapshotUrl("https://plants.example/", today, listOf(plant(1))).split("#plants=")
        assertEquals("https://plants.example/", page)
        assertEquals(
            """{"today":"2027-01-02","plants":[{"id":1,"name":"Žižu","species":"Fern","waterEveryDays":3,""" +
                """"lastWatered":"2026-12-29","nextWatering":"2027-01-01","daysLate":1}]}""",
            String(Base64.getUrlDecoder().decode(plants)),
        )
    }

    @Test
    fun `many plants still make a short enough address`() {
        assertTrue(snapshotUrl("https://plants.example/", today, List(1_000) { plant(it.toLong()) }).length < 16_000)
    }
}
