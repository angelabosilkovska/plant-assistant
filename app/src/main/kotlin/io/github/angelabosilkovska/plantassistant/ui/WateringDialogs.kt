package io.github.angelabosilkovska.plantassistant.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.domain.Plant

/** The only way a request from the assistant reaches the database. Back or a tap outside counts as no. */
@Composable
fun ConfirmWateringDialog(plant: Plant, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_drop), contentDescription = null) },
        title = { Text(stringResource(R.string.confirm_title, plant.name)) },
        text = { Text(stringResource(R.string.confirm_text)) },
        confirmButton = { TextButton(onConfirm) { Text(stringResource(R.string.confirm_yes)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.confirm_no)) } },
    )
}
