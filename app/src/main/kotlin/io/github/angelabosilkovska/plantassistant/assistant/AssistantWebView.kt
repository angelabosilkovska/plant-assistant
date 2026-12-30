package io.github.angelabosilkovska.plantassistant.assistant

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.net.toUri
import io.github.angelabosilkovska.plantassistant.BuildConfig

/** What the screen needs to hear from the WebView. */
interface PageListener {
    fun onStarted(host: String)
    fun onFinished()
    fun onFailed()
    fun onCrashed()
    fun onHistoryChanged(canGoBack: Boolean)
}

@SuppressLint("SetJavaScriptEnabled") // The chat is JavaScript. NavigationPolicy limits whose JavaScript runs.
fun createAssistantWebView(
    context: Context,
    policy: NavigationPolicy,
    listener: PageListener,
): WebView = WebView(context).apply {
    // Without this, AndroidView measures the WebView as WRAP_CONTENT and `height: 100%` in the page becomes 0.
    layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
    WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
    settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true // The SDK keeps its free-answer count and conversation there.
        allowFileAccess = false
        allowContentAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
    }
    setBackgroundColor(Color.TRANSPARENT) // Shows the app's own colour until the page draws, also in the dark theme.
    webViewClient = AssistantWebViewClient(policy, listener)
}

private class AssistantWebViewClient(
    private val policy: NavigationPolicy,
    private val listener: PageListener,
) : WebViewClient() {

    // WebView also calls onPageFinished for a page that failed.
    private var failed = false

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
        when (policy.decide(request.url.toString())) {
            NavigationPolicy.Decision.IN_APP -> false
            NavigationPolicy.Decision.BROWSER -> {
                // Only a tap may open the browser, so a page cannot do it on its own.
                if (request.isForMainFrame && request.hasGesture()) openInBrowser(view.context, request.url)
                true
            }
            NavigationPolicy.Decision.BLOCK -> true
        }

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        failed = false
        listener.onStarted(url.toUri().host.orEmpty())
    }

    override fun onPageFinished(view: WebView, url: String) {
        if (!failed) listener.onFinished()
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (request.isForMainFrame) fail()
    }

    /** The server answered, but with an error such as 404 or 500. */
    override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
        if (request.isForMainFrame) fail()
    }

    private fun fail() {
        failed = true
        listener.onFailed()
    }

    /** Returning true says we handled it. Otherwise Android closes the whole app. */
    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        listener.onCrashed()
        return true
    }

    override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
        listener.onHistoryChanged(view.canGoBack())
    }

    private fun openInBrowser(context: Context, uri: Uri) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            // The phone has no browser. There is nothing useful to open.
        }
    }
}
