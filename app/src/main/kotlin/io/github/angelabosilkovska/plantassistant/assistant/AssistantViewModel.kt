package io.github.angelabosilkovska.plantassistant.assistant

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.angelabosilkovska.plantassistant.data.DateProvider
import io.github.angelabosilkovska.plantassistant.data.PlantRepository
import io.github.angelabosilkovska.plantassistant.tools.PlantTools
import io.github.angelabosilkovska.plantassistant.tools.WateringConfirmation
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Gives the screen its tools and the question that a tool may be waiting on. Hilt builds both. */
@HiltViewModel
class AssistantViewModel @Inject constructor(
    val tools: PlantTools,
    confirmation: WateringConfirmation,
    private val repository: PlantRepository,
    private val dates: DateProvider,
) : ViewModel() {
    val question = confirmation.question

    /** The page's address for a browser, which cannot call Kotlin, so the address carries the plants. */
    suspend fun snapshotUrl(pageUrl: String): String =
        snapshotUrl(pageUrl, dates.today(), repository.plants.first())
}
