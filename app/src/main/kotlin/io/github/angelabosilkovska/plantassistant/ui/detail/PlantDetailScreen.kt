package io.github.angelabosilkovska.plantassistant.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.domain.Plant
import io.github.angelabosilkovska.plantassistant.domain.PlantDetail
import io.github.angelabosilkovska.plantassistant.domain.WateringRecord
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus
import io.github.angelabosilkovska.plantassistant.ui.BackButton
import io.github.angelabosilkovska.plantassistant.ui.LateChip
import io.github.angelabosilkovska.plantassistant.ui.Loading
import io.github.angelabosilkovska.plantassistant.ui.StatusChip
import io.github.angelabosilkovska.plantassistant.ui.list.speciesAndInterval
import io.github.angelabosilkovska.plantassistant.ui.theme.PlantTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun PlantDetailScreen(onBack: () -> Unit, viewModel: PlantDetailViewModel = hiltViewModel()) {
    val detail by viewModel.detail.collectAsStateWithLifecycle()
    PlantDetailContent(detail, onBack, onWaterClick = viewModel::waterToday)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailContent(detail: PlantDetail?, onBack: () -> Unit, onWaterClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.plant?.name.orEmpty()) },
                navigationIcon = { BackButton(onBack) },
            )
        },
    ) { padding ->
        if (detail == null) {
            Loading(stringResource(R.string.loading_plants), Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            item { Summary(detail, onWaterClick) }
            item {
                Text(
                    stringResource(R.string.history),
                    style = MaterialTheme.typography.titleMedium,
                    // Lets TalkBack users jump between headings.
                    modifier = Modifier.padding(top = 28.dp, bottom = 4.dp).semantics { heading() },
                )
            }
            if (detail.history.isEmpty()) item { Text(stringResource(R.string.no_history)) }
            items(detail.history, key = { it.date.toEpochDay() }) { HistoryRow(it, Modifier.animateItem()) }
        }
    }
}

@Composable
private fun Summary(detail: PlantDetail, onWaterClick: () -> Unit) {
    val plant = detail.plant
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(speciesAndInterval(plant), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.next_watering, formatDate(plant.dueOn)), Modifier.weight(1f, fill = false))
            StatusChip(plant.status)
        }
        Button(
            onClick = onWaterClick,
            enabled = !detail.wateredToday,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) {
            Icon(painterResource(R.drawable.ic_drop), contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(if (detail.wateredToday) R.string.watered_today else R.string.mark_watered))
        }
    }
}

@Composable
private fun HistoryRow(record: WateringRecord, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(formatDate(record.date), Modifier.weight(1f))
            record.daysLate?.let { LateChip(it) }
        }
        HorizontalDivider()
    }
}

/** The date in the phone's own language and order. */
private fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

@Preview
@Composable
private fun PlantDetailPreview() {
    val today = LocalDate.of(2027, 1, 2)
    PlantTheme {
        PlantDetailContent(
            PlantDetail(
                Plant(1, "Basil Rathbone", "Basil", 2, today.minusDays(5), today.minusDays(3), WateringStatus.Late(3)),
                history = listOf(WateringRecord(today.minusDays(5), 1), WateringRecord(today.minusDays(8), null)),
                wateredToday = false,
            ),
            onBack = {},
            onWaterClick = {},
        )
    }
}
