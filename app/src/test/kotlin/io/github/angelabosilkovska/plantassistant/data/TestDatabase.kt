package io.github.angelabosilkovska.plantassistant.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate

val TEST_TODAY: LocalDate = LocalDate.of(2027, 1, 2)

/** A real Room database in memory, filled with the sample plants as if first opened on [TEST_TODAY]. */
fun testDatabase(): PlantDatabase =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PlantDatabase::class.java)
        .addCallback(SampleData { TEST_TODAY })
        .build()

fun PlantDatabase.testRepository() = PlantRepository(plantDao()) { TEST_TODAY }
