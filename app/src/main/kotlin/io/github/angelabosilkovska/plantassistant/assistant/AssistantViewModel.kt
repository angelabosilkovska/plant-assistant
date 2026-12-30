package io.github.angelabosilkovska.plantassistant.assistant

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.angelabosilkovska.plantassistant.tools.PlantTools
import io.github.angelabosilkovska.plantassistant.tools.WateringConfirmation
import javax.inject.Inject

/** Gives the screen its tools and the question that a tool may be waiting on. Hilt builds both. */
@HiltViewModel
class AssistantViewModel @Inject constructor(
    val tools: PlantTools,
    confirmation: WateringConfirmation,
) : ViewModel() {
    val question = confirmation.question
}
