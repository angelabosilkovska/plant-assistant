package io.github.angelabosilkovska.plantassistant.assistant

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import io.github.angelabosilkovska.plantassistant.tools.PlantTools
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Lets our page, and no other, call [PlantTools]. */
class ToolBridge(private val tools: PlantTools, private val scope: CoroutineScope) {

    /**
     * Adds `window.plantBridge` to pages of [pageOrigin]. WebView itself enforces the origin: a page from anywhere
     * else, such as a sign-in page, never gets the object. `addJavascriptInterface` has no such limit.
     *
     * Call it before the page loads, and only when [isSupported].
     */
    @SuppressLint("RequiresFeature") // The caller checks isSupported().
    fun attachTo(webView: WebView, pageOrigin: String) {
        WebViewCompat.addWebMessageListener(
            webView, "plantBridge", setOf(pageOrigin),
        ) { _, message, _, isMainFrame, reply ->
            val request = if (isMainFrame) BridgeProtocol.parse(message.data) else null
            if (request != null) {
                scope.launch {
                    val result = tools.call(request.tool, request.args)
                    reply.postMessage(BridgeProtocol.reply(request.id, result))
                }
            }
        }
    }

    companion object {
        fun isSupported(): Boolean = WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)
    }
}
