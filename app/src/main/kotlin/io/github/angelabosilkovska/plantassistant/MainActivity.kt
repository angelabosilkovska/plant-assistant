package io.github.angelabosilkovska.plantassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.github.angelabosilkovska.plantassistant.ui.PlantNavigation
import io.github.angelabosilkovska.plantassistant.ui.theme.PlantTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlantTheme {
                PlantNavigation()
            }
        }
    }
}
