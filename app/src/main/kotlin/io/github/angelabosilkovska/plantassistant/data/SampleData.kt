package io.github.angelabosilkovska.plantassistant.data

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Fills a new database with sample plants. Room calls [onCreate] once, before the first query returns, so no screen or
 * tool can see the database half filled.
 *
 * Dates count back from the day of first launch, so there are always some late plants to ask about.
 */
class SampleData(private val dates: DateProvider) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        val today = dates.today()
        PLANTS.forEachIndexed { index, plant ->
            val id = index + 1L
            db.execSQL(
                "INSERT INTO plants (id, name, species, intervalDays) VALUES (?, ?, ?, ?)",
                arrayOf<Any>(id, plant.name, plant.species, plant.intervalDays),
            )
            plant.wateredDaysAgo.forEach { daysAgo ->
                db.execSQL(
                    "INSERT INTO waterings (plantId, wateredOn) VALUES (?, ?)",
                    arrayOf<Any>(id, today.minusDays(daysAgo.toLong()).toEpochDay()),
                )
            }
        }
    }

    private class SamplePlant(
        val name: String,
        val species: String,
        val intervalDays: Int,
        val wateredDaysAgo: List<Int>,
    )

    private companion object {
        val PLANTS = listOf(
            SamplePlant("Basil Rathbone", "Basil", 2, listOf(5, 7, 9, 12, 14)), // 3 days late
            SamplePlant("Fernando", "Boston fern", 3, listOf(4, 7, 11, 14)), // 1 day late
            SamplePlant("Monty", "Monstera", 7, listOf(7, 14, 23)), // due today
            SamplePlant("Sir Leafsalot", "Peace lily", 5, listOf(4, 9, 15, 20)), // tomorrow
            SamplePlant("Slinky", "Snake plant", 14, listOf(10, 24)),
            SamplePlant("Ivy League", "Golden pothos", 7, listOf(0, 8, 15)), // watered today
            SamplePlant("Vera", "Aloe vera", 14, listOf(5, 19, 36)),
            SamplePlant("Spike", "Cactus", 21, listOf(6, 27)),
        )
    }
}
