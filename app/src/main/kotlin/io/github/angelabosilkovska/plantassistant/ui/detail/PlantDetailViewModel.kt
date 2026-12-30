package io.github.angelabosilkovska.plantassistant.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.angelabosilkovska.plantassistant.data.PlantRepository
import io.github.angelabosilkovska.plantassistant.domain.PlantDetail
import io.github.angelabosilkovska.plantassistant.ui.PlantDetailRoute
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PlantDetailViewModel @Inject constructor(
    // Holds the navigation arguments. Android restores it after it has closed the app in the background.
    savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
) : ViewModel() {

    private val plantId = savedStateHandle.toRoute<PlantDetailRoute>().plantId

    /** Null until the database has answered. */
    val detail: StateFlow<PlantDetail?> = repository.plantDetail(plantId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)

    /** Only writes. The screen updates because [detail] watches the same tables. */
    fun waterToday() {
        viewModelScope.launch { repository.waterToday(plantId) }
    }
}
