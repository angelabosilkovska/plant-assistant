package io.github.angelabosilkovska.plantassistant.tools

import dagger.hilt.android.scopes.ViewModelScoped
import io.github.angelabosilkovska.plantassistant.domain.Plant
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** "Did you water this plant?", waiting for the user's answer. */
class WateringQuestion(val plant: Plant) {
    private val reply = CompletableDeferred<Boolean>()

    fun answer(confirmed: Boolean) {
        reply.complete(confirmed)
    }

    suspend fun await(): Boolean = reply.await()
}

/**
 * Joins a tool, which waits for an answer, to the screen, which shows the question and gets the tap.
 *
 * ViewModelScoped: Hilt gives the same object to the tools and to the screen's ViewModel.
 */
@ViewModelScoped
class WateringConfirmation @Inject constructor() {

    private val currentQuestion = MutableStateFlow<WateringQuestion?>(null)
    val question: StateFlow<WateringQuestion?> = currentQuestion.asStateFlow()

    // The model may call the tool for several plants at once. The user gets one question at a time.
    private val oneAtATime = Mutex()

    /** Suspends until the user answers. Cancelling the caller also takes the question off the screen. */
    suspend fun ask(plant: Plant): Boolean = oneAtATime.withLock {
        val question = WateringQuestion(plant)
        currentQuestion.value = question
        try {
            question.await()
        } finally {
            currentQuestion.value = null
        }
    }
}
