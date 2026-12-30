package io.github.angelabosilkovska.plantassistant.assistant

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import io.github.angelabosilkovska.plantassistant.tools.PlantTools
import io.github.angelabosilkovska.plantassistant.tools.ToolResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Lets our page, and no other, call [PlantTools]. Used from the main thread only, as WebView is. */
class ToolBridge(private val tools: PlantTools, private val scope: CoroutineScope) {

    /** The calls still running, by id, so the page can cancel one. */
    private val running = mutableMapOf<String, Job>()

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
            if (isMainFrame) receive(message.data) { reply.postMessage(it) }
        }
    }

    fun receive(message: String?, reply: (String) -> Unit) {
        when (val request = BridgeProtocol.parse(message)) {
            null -> Unit // Not from our code, and without an id there is nobody to answer.
            is PageMessage.Cancel -> running[request.id]?.cancel()
            is PageMessage.Call -> if (request.id !in running) {
                val job = scope.launch { reply(BridgeProtocol.reply(request.id, run(request))) }
                running[request.id] = job
                job.invokeOnCompletion { running.remove(request.id) }
            }
        }
    }

    /** For a page that is going away: nobody is left to read the replies, or to have asked the question on screen. */
    fun cancelAll() = running.values.toList().forEach { it.cancel() }

    /** Turns an unexpected exception into an error reply, so a bug in a tool cannot crash the app. */
    private suspend fun run(request: PageMessage.Call): ToolResult = try {
        tools.call(request.tool, request.args)
    } catch (e: CancellationException) {
        throw e // How a coroutine stops. Catching it here would keep a cancelled call running.
    } catch (e: Exception) {
        Log.w("ToolBridge", "A tool failed", e)
        ToolResult.Failure("internal_error", "The app could not do that.")
    }

    companion object {
        fun isSupported(): Boolean = WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)
    }
}
