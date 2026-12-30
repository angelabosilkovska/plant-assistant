package io.github.angelabosilkovska.plantassistant.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.domain.WateringStatus

@Composable
fun StatusChip(status: WateringStatus) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        is WateringStatus.Late -> LateChip(status.days)
        WateringStatus.DueToday ->
            Chip(stringResource(R.string.due_today), colors.secondaryContainer, colors.onSecondaryContainer)
        is WateringStatus.Upcoming -> Chip(
            pluralStringResource(R.plurals.due_in_days, status.inDays, status.inDays),
            colors.surfaceVariant,
            colors.onSurfaceVariant,
        )
    }
}

/** Green when on time, amber for one day late, red from two days. The text says it too, not only the colour. */
@Composable
fun LateChip(daysLate: Int) {
    val colors = MaterialTheme.colorScheme
    val text = if (daysLate == 0) {
        stringResource(R.string.on_time)
    } else {
        pluralStringResource(R.plurals.days_late, daysLate, daysLate)
    }
    when (daysLate) {
        0 -> Chip(text, colors.primaryContainer, colors.onPrimaryContainer)
        1 -> Chip(text, colors.tertiaryContainer, colors.onTertiaryContainer)
        else -> Chip(text, colors.errorContainer, colors.onErrorContainer)
    }
}

@Composable
private fun Chip(text: String, background: Color, textColor: Color) {
    Surface(color = background, contentColor = textColor, shape = CircleShape) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.back))
    }
}

/** A spinner with [label] for TalkBack, which cannot describe a bare spinner. */
@Composable
fun Loading(label: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = label })
    }
}
