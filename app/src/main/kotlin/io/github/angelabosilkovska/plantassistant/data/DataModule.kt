package io.github.angelabosilkovska.plantassistant.data

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    fun dateProvider(): DateProvider = DateProvider { LocalDate.now() }

    // One instance for the whole app: Room can only announce changes made through the same database object.
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context, dates: DateProvider): PlantDatabase =
        Room.databaseBuilder(context, PlantDatabase::class.java, "plants.db")
            .addCallback(SampleData(dates))
            .build()

    @Provides
    fun plantDao(database: PlantDatabase): PlantDao = database.plantDao()
}
