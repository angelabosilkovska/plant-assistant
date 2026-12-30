package io.github.angelabosilkovska.plantassistant.link

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.data.PlantRepository
import io.github.angelabosilkovska.plantassistant.domain.PlantDetail
import io.github.angelabosilkovska.plantassistant.ui.ConfirmWateringDialog
import io.github.angelabosilkovska.plantassistant.ui.MessageDialog
import io.github.angelabosilkovska.plantassistant.ui.theme.PlantTheme
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Asks about the watering in a link from the browser, over the browser. Closing it returns to the chat there.
 *
 * It is a small activity of its own because any page or app can open it. All a link can do is make this question appear.
 */
@AndroidEntryPoint
class ConfirmWateringActivity : ComponentActivity() {

    @Inject
    lateinit var repository: PlantRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val plantId = plantIdFromLink(intent.dataString)
        lifecycleScope.launch {
            val detail = plantId?.let { repository.plantDetail(it).first() }
            setContent {
                PlantTheme { WaterLinkDialog(detail, onConfirm = ::water, onDismiss = ::finish) }
            }
        }
    }

    private fun water(plantId: Long) {
        lifecycleScope.launch {
            repository.waterToday(plantId)
            Toast.makeText(this@ConfirmWateringActivity, R.string.recorded, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}

/** @param detail null when the link matches no plant. */
@Composable
fun WaterLinkDialog(detail: PlantDetail?, onConfirm: (plantId: Long) -> Unit, onDismiss: () -> Unit) {
    when {
        detail == null -> MessageDialog(stringResource(R.string.unknown_link), onDismiss)
        detail.wateredToday -> MessageDialog(stringResource(R.string.already_recorded, detail.plant.name), onDismiss)
        else -> ConfirmWateringDialog(
            plant = detail.plant,
            reason = stringResource(R.string.confirm_text_link),
            onConfirm = { onConfirm(detail.plant.id) },
            onDismiss = onDismiss,
        )
    }
}
