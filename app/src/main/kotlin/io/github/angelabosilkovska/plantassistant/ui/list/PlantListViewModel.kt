package io.github.angelabosilkovska.plantassistant.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.angelabosilkovska.plantassistant.data.PlantRepository
import io.github.angelabosilkovska.plantassistant.domain.Plant
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class PlantListViewModel @Inject constructor(repository: PlantRepository) : ViewModel() {

    /**
     * Null until the database has answered.
     *
     * WhileSubscribed(5_000) keeps the query alive through a rotation, and stops it five seconds after the screen is
     * gone. Coming back later starts it again, which also works out "today" again, for example the next morning.
     */
    val plants: StateFlow<List<Plant>?> =
        repository.plants.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)
}
