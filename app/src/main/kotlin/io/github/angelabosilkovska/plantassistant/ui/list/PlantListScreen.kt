package io.github.angelabosilkovska.plantassistant.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.domain.Plant
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import io.github.angelabosilkovska.plantassistant.ui.Loading
import io.github.angelabosilkovska.plantassistant.ui.StatusChip
import io.github.angelabosilkovska.plantassistant.ui.theme.PlantTheme
import java.time.LocalDate

/** Connects the ViewModel to [PlantListContent]. Collecting stops while the app is in the background. */
@Composable
fun PlantListScreen(
    onPlantClick: (plantId: Long) -> Unit,
    onAskClick: () -> Unit,
    viewModel: PlantListViewModel = hiltViewModel(),
) {
    val plants by viewModel.plants.collectAsStateWithLifecycle()
    PlantListContent(plants, onPlantClick, onAskClick)
}

/** Only draws what it is given, so a test or a preview can show it without a database. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListContent(plants: List<Plant>?, onPlantClick: (plantId: Long) -> Unit, onAskClick: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        floatingActionButton = {
            val label = stringResource(R.string.ask_assistant)
            ExtendedFloatingActionButton(
                onClick = onAskClick,
                // This button hides its text from TalkBack, so the icon has to carry the label.
                icon = { Icon(painterResource(R.drawable.ic_chat), contentDescription = label) },
                text = { Text(label) },
            )
        },
    ) { padding ->
        if (plants == null) {
            Loading(stringResource(R.string.loading_plants), Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            // The space at the bottom lets the last plant scroll clear of the button.
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // The key lets Compose follow a plant that moves in the list, and animate the move.
            items(plants, key = { it.id }) { plant ->
                PlantCard(plant, onClick = { onPlantClick(plant.id) }, Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun PlantCard(plant: Plant, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick, modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // weight(1f) gives the text all the width that the chip leaves over.
            Column(Modifier.weight(1f)) {
                Text(plant.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    speciesAndInterval(plant),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusChip(plant.status)
        }
    }
}

@Composable
fun speciesAndInterval(plant: Plant): String = stringResource(
    R.string.species_and_interval,
    plant.species,
    pluralStringResource(R.plurals.water_every, plant.intervalDays, plant.intervalDays),
)

@Preview
@Composable
private fun PlantListPreview() {
    val today = LocalDate.of(2027, 1, 2)
    PlantTheme {
        PlantListContent(
            plants = listOf(
                Plant(1, "Basil Rathbone", "Basil", 2, today, today, WateringStatus.Late(3)),
                Plant(2, "Monty", "Monstera", 7, today, today, WateringStatus.DueToday),
                Plant(3, "Spike", "Cactus", 21, today, today, WateringStatus.Upcoming(15)),
            ),
            onPlantClick = {},
            onAskClick = {},
        )
    }
}
