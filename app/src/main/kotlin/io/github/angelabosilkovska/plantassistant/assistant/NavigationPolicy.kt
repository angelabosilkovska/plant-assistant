package io.github.angelabosilkovska.plantassistant.assistant

import java.net.URI
import java.net.URISyntaxException

/** Decides which addresses may open in the WebView. */
class NavigationPolicy(private val pageOrigin: String) {

    enum class Decision { IN_APP, BROWSER, BLOCK }

    fun decide(url: String): Decision {
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            return Decision.BLOCK
        }
        // "https://user@host" can make one site look like another, and no page we open needs it.
        if (uri.host == null || uri.rawUserInfo != null) return Decision.BLOCK
        val origin = "${uri.scheme}://${uri.rawAuthority}"
        return when {
            origin == pageOrigin || origin in SIGN_IN_ORIGINS -> Decision.IN_APP
            uri.scheme == "https" -> Decision.BROWSER
            // Includes intent:, file: and every app's own scheme: a page cannot start other apps.
            else -> Decision.BLOCK
        }
    }

    private companion object {
        // In a WebView the SDK signs in by sending the page itself to these sites and waiting for it to come back.
        // Opened in a browser instead, the sign-in would finish there and never reach this app.
        val SIGN_IN_ORIGINS = setOf("https://plan.tensorpass.app", "https://openrouter.ai")
    }
}
