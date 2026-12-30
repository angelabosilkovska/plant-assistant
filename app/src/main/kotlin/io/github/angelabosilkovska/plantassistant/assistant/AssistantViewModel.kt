package io.github.angelabosilkovska.plantassistant.assistant

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.angelabosilkovska.plantassistant.tools.PlantTools
import javax.inject.Inject

/** Gives the screen its tools, which Hilt builds with the app's one database. */
@HiltViewModel
class AssistantViewModel @Inject constructor(val tools: PlantTools) : ViewModel()
