package io.github.angelabosilkovska.plantassistant.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val species: String,
    val intervalDays: Int,
)

/** The key is the plant and the day together, so the database itself allows one watering per plant per day. */
@Entity(
    tableName = "waterings",
    primaryKeys = ["plantId", "wateredOn"],
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class WateringEntity(val plantId: Long, val wateredOn: LocalDate)

/** The result of [PlantDao.observePlants]: a plant and its latest watering. Not a table. */
data class PlantWithLastWatering(
    val id: Long,
    val name: String,
    val species: String,
    val intervalDays: Int,
    val lastWateredOn: LocalDate?,
)

/** Room runs a query that returns a [Flow] again whenever one of its tables changes. */
@Dao
interface PlantDao {

    @Query(
        """
        SELECT plants.*, MAX(waterings.wateredOn) AS lastWateredOn
        FROM plants LEFT JOIN waterings ON waterings.plantId = plants.id
        GROUP BY plants.id
        """,
    )
    fun observePlants(): Flow<List<PlantWithLastWatering>>

    @Query("SELECT wateredOn FROM waterings WHERE plantId = :plantId")
    fun observeWaterings(plantId: Long): Flow<List<LocalDate>>

    /** Returns -1 when that plant already has a watering on that day. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWatering(watering: WateringEntity): Long
}

/** SQLite has no date type. Days since 1970 sort and compare correctly as plain numbers. */
class DateConverter {
    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun toDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)
}

@Database(entities = [PlantEntity::class, WateringEntity::class], version = 1)
@TypeConverters(DateConverter::class)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
}
