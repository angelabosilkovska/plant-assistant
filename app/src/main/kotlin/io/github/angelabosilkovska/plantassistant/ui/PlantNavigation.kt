package io.github.angelabosilkovska.plantassistant.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.angelabosilkovska.plantassistant.assistant.AssistantScreen
import io.github.angelabosilkovska.plantassistant.ui.detail.PlantDetailScreen
import io.github.angelabosilkovska.plantassistant.ui.list.PlantListScreen
import kotlinx.serialization.Serializable

// One type per screen. Its properties are the screen's arguments, so the compiler checks them.
@Serializable
data object PlantListRoute

@Serializable
data class PlantDetailRoute(val plantId: Long)

@Serializable
data object AssistantRoute

/** The back stack is saved by the controller, so rotation and process death return to the same screen. */
@Composable
fun PlantNavigation() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = PlantListRoute) {
        composable<PlantListRoute> {
            PlantListScreen(
                // launchSingleTop: a double tap does not open the screen twice.
                onPlantClick = { navController.navigate(PlantDetailRoute(it)) { launchSingleTop = true } },
                onAskClick = { navController.navigate(AssistantRoute) { launchSingleTop = true } },
            )
        }
        // dropUnlessResumed: a double tap on Back does not also close the screen below.
        composable<PlantDetailRoute> {
            PlantDetailScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
        composable<AssistantRoute> {
            AssistantScreen(onBack = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
