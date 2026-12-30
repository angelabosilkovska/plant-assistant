package io.github.angelabosilkovska.plantassistant.assistant

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.angelabosilkovska.plantassistant.BuildConfig
import io.github.angelabosilkovska.plantassistant.R
import io.github.angelabosilkovska.plantassistant.ui.BackButton
import io.github.angelabosilkovska.plantassistant.ui.ConfirmWateringDialog
import io.github.angelabosilkovska.plantassistant.ui.Loading
import kotlinx.coroutines.launch

/** CRASHED: Android ended the WebView's own process, for example to free memory. That WebView is of no more use. */
private enum class PageState { LOADING, READY, FAILED, CRASHED }

private const val PAGE_URL = "${BuildConfig.PAGE_ORIGIN}/"
private val PAGE_HOST = PAGE_URL.toUri().host

/** The chat page in a WebView, with native loading and error states over it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(onBack: () -> Unit, viewModel: AssistantViewModel = hiltViewModel()) {
    // `remember` keeps these values while Compose redraws. Changing a mutableStateOf value triggers that redraw.
    var pageState by remember { mutableStateOf(PageState.LOADING) }
    var signInHost by remember { mutableStateOf<String?>(null) }
    var pageCanGoBack by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    // Cancelled when the screen leaves, which also stops any tool still running.
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val bridge = remember { ToolBridge(viewModel.tools, scope) }

    val listener = remember {
        object : PageListener {
            override fun onStarted(host: String) {
                pageState = PageState.LOADING
                bridge.cancelAll()
                signInHost = host.takeIf { it != PAGE_HOST }
            }
            override fun onFinished() { pageState = PageState.READY }
            override fun onFailed() { pageState = PageState.FAILED }
            override fun onCrashed() { pageState = PageState.CRASHED }
            override fun onHistoryChanged(canGoBack: Boolean) { pageCanGoBack = canGoBack }
        }
    }

    // Back returns from a sign-in page to the chat before it leaves the app.
    BackHandler(enabled = pageCanGoBack) { webView?.goBack() }

    // The question a log_watering call is waiting on, drawn by the app so the page cannot fake or skip it.
    val question by viewModel.question.collectAsStateWithLifecycle()
    question?.let {
        ConfirmWateringDialog(
            plant = it.plant,
            reason = stringResource(R.string.confirm_text_assistant),
            onConfirm = { it.answer(true) },
            onDismiss = { it.answer(false) },
        )
    }

    Scaffold(
        // Shows whose page this is during a sign-in, since a WebView has no address bar.
        topBar = {
            TopAppBar(
                title = { Text(signInHost ?: stringResource(R.string.assistant)) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    TextButton(onClick = { scope.launch { openInCustomTab(context, viewModel.snapshotUrl(PAGE_URL)) } }) {
                        Text(stringResource(R.string.use_my_own_ai))
                    }
                },
            )
        },
        // safeDrawing includes the keyboard, so the question box stays above it.
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (!ToolBridge.isSupported()) {
                Message(title = stringResource(R.string.webview_too_old))
                return@Box
            }
            // Leaving the WebView out after a crash releases it. Trying again puts a new one in.
            if (pageState != PageState.CRASHED) {
                // AndroidView puts a classic View inside Compose. The factory runs once, not on every redraw.
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        createAssistantWebView(context, NavigationPolicy(BuildConfig.PAGE_ORIGIN), listener).also {
                            bridge.attachTo(it, BuildConfig.PAGE_ORIGIN)
                            it.loadUrl(PAGE_URL)
                            webView = it
                        }
                    },
                    onRelease = {
                        bridge.cancelAll()
                        webView = null
                        it.destroy()
                    },
                )
            }
            when (pageState) {
                PageState.LOADING -> Loading(stringResource(R.string.loading))
                PageState.READY -> Unit
                PageState.FAILED -> Message(
                    title = stringResource(R.string.page_failed_title),
                    text = stringResource(R.string.page_failed_text),
                    onRetry = { webView?.loadUrl(PAGE_URL) },
                )
                PageState.CRASHED -> Message(
                    title = stringResource(R.string.page_crashed_title),
                    text = stringResource(R.string.page_crashed_text),
                    onRetry = {
                        pageCanGoBack = false
                        pageState = PageState.LOADING
                    },
                )
            }
        }
    }
}

@Composable
private fun Message(title: String, text: String? = null, onRetry: (() -> Unit)? = null) {
    // The Surface covers WebView's own error page.
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            if (text != null) Text(text, textAlign = TextAlign.Center)
            if (onRetry != null) Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
}
