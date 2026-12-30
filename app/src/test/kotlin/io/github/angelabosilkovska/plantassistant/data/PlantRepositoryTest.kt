package io.github.angelabosilkovska.plantassistant.data

import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlantRepositoryTest {

    private val database = testDatabase()
    private val repository = database.testRepository()

    @After
    fun close() = database.close()

    @Test
    fun `a new database has the sample plants, most urgent first`() = runTest {
        val plants = repository.plants.first()
        assertEquals(8, plants.size)
        assertEquals(
            listOf(
                "Basil Rathbone" to WateringStatus.Late(3),
                "Fernando" to WateringStatus.Late(1),
                "Monty" to WateringStatus.DueToday,
                "Sir Leafsalot" to WateringStatus.Upcoming(1),
            ),
            plants.take(4).map { it.name to it.status },
        )
    }

    @Test
    fun `watering a late plant updates its status and history`() = runTest {
        val basil = repository.plants.first().first()
        assertTrue(repository.waterToday(basil.id))

        val detail = repository.plantDetail(basil.id).first()!!
        assertEquals(WateringStatus.Upcoming(2), detail.plant.status)
        assertTrue(detail.wateredToday)
        assertEquals(TEST_TODAY, detail.history.first().date)
        assertEquals(3, detail.history.first().daysLate)
    }

    @Test
    fun `a second watering on the same day changes nothing`() = runTest {
        val basil = repository.plants.first().first()
        repository.waterToday(basil.id)
        val before = repository.plantDetail(basil.id).first()

        assertFalse(repository.waterToday(basil.id))
        assertEquals(before, repository.plantDetail(basil.id).first())
    }

    @Test
    fun `an unknown plant has no detail`() = runTest {
        assertNull(repository.plantDetail(999).first())
    }
}
