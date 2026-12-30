package io.github.angelabosilkovska.plantassistant.assistant

import android.content.ActivityNotFoundException
import android.content.Context
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.domain.Plant
import io.github.angelabosilkovska.plantassistant.tools.plantsJson
import java.time.LocalDate
import java.util.Base64

// "Use my own AI". A WebView cannot reach the user's TensorPass wallet, but the phone's browser can, so the same page
// opens in a Custom Tab. The page's half is `web/src/snapshot.ts`.

private const val MAX_PLANTS = 50 // Keeps the address short. The most urgent plants come first.

/** Puts the plants after the #. A browser never sends that part of an address to a server. */
fun snapshotUrl(pageUrl: String, today: LocalDate, plants: List<Plant>): String {
    val json = plantsJson(today, plants.take(MAX_PLANTS)).toString()
    return "$pageUrl#plants=" + Base64.getUrlEncoder().withoutPadding().encodeToString(json.toByteArray())
}

fun openInCustomTab(context: Context, url: String) {
    val customTab = CustomTabsIntent.Builder()
        .setShowTitle(true)
        .setShareState(CustomTabsIntent.SHARE_STATE_OFF) // The address may still hold the plants.
        .build()
    try {
        customTab.launchUrl(context, url.toUri())
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.no_browser, Toast.LENGTH_LONG).show()
    }
}
