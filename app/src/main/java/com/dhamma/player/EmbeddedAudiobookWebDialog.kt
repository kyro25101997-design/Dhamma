package com.dhamma.player

import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import com.dhamma.player.data.ExternalMediaSource

private fun audiobookWebUrl(rawUrl: String): String {
    return runCatching {
        val uri = Uri.parse(rawUrl)
        val host = uri.host?.lowercase().orEmpty()
        if (host == "youtube.com" || host == "www.youtube.com" ||
            host == "m.youtube.com" || host == "youtu.be") {
            uri.buildUpon().scheme("https").authority("m.youtube.com").build().toString()
        } else rawUrl
    }.getOrDefault(rawUrl)
}

@Composable
internal fun EmbeddedAudiobookWebDialog(
    source: ExternalMediaSource,
    onDismiss: () -> Unit
) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var pageProgress by remember { mutableIntStateOf(0) }
    val targetUrl = remember(source.url) { audiobookWebUrl(source.url) }

    BackHandler {
        val current = webView
        if (current?.canGoBack() == true) current.goBack() else onDismiss()
    }

    DisposableEffect(webView) {
        onDispose {
            webView?.stopLoading()
            webView?.loadUrl("about:blank")
            webView?.removeAllViews()
            webView?.destroy()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            color = Color(0xFF35131F),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(source.name, color = Color(0xFFD8B66A), fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Dhamma App အတွင်း ဖွင့်ထားသည်",
                            color = Color(0xFFFFF8EC).copy(alpha = .65f), fontSize = 10.sp)
                    }
                    TextButton(onClick = {
                        loadError = null
                        isLoading = true
                        webView?.loadUrl(targetUrl)
                    }) { Text("ပြန်ဖွင့်", color = Color(0xFFD8B66A)) }
                    TextButton(onClick = onDismiss) {
                        Text("ပိတ်ရန်", color = Color(0xFFFFF8EC))
                    }
                }

                if (isLoading && loadError == null) {
                    LinearProgressIndicator(
                        progress = { pageProgress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFD8B66A),
                        trackColor = Color(0xFFD8B66A).copy(alpha = .18f)
                    )
                }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            WebView(viewContext).apply {
                                webView = this
                                setBackgroundColor(android.graphics.Color.WHITE)
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    databaseEnabled = true
                                    mediaPlaybackRequiresUserGesture = true
                                    loadsImagesAutomatically = true
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    setSupportMultipleWindows(false)
                                    javaScriptCanOpenWindowsAutomatically = false
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    cacheMode = WebSettings.LOAD_DEFAULT
                                    userAgentString = userAgentString
                                        .replace("; wv", "")
                                        .replace("Version/4.0 ", "")
                                }
                                CookieManager.getInstance().also { cookieManager ->
                                    cookieManager.setAcceptCookie(true)
                                    cookieManager.setAcceptThirdPartyCookies(this, true)
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView, newProgress: Int) {
                                        pageProgress = newProgress
                                        if (newProgress >= 100 && loadError == null) isLoading = false
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                                        isLoading = true
                                        loadError = null
                                        pageProgress = 0
                                    }

                                    override fun onPageFinished(view: WebView, url: String) {
                                        isLoading = false
                                        CookieManager.getInstance().flush()
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView,
                                        request: WebResourceRequest
                                    ): Boolean {
                                        val scheme = request.url.scheme?.lowercase()
                                        return scheme != "https" && scheme != "http"
                                    }

                                    override fun onReceivedError(
                                        view: WebView,
                                        request: WebResourceRequest,
                                        error: WebResourceError
                                    ) {
                                        if (request.isForMainFrame) {
                                            isLoading = false
                                            loadError = when (error.errorCode) {
                                                ERROR_HOST_LOOKUP, ERROR_CONNECT, ERROR_TIMEOUT ->
                                                    "အင်တာနက်ချိတ်ဆက်မှု မရပါ။ အင်တာနက်ကို စစ်ဆေးပြီး ပြန်ဖွင့်ပါ။"
                                                else -> "YouTube စာမျက်နှာကို ဖွင့်မရပါ။ ပြန်လည်ကြိုးစားပါ။"
                                            }
                                        }
                                    }

                                    override fun onReceivedHttpError(
                                        view: WebView,
                                        request: WebResourceRequest,
                                        errorResponse: android.webkit.WebResourceResponse
                                    ) {
                                        if (request.isForMainFrame && errorResponse.statusCode >= 400) {
                                            isLoading = false
                                            loadError = "YouTube က စာမျက်နှာကို ပြန်မပေးနိုင်ပါ (" +
                                                errorResponse.statusCode + ")။ ပြန်ဖွင့်ကြည့်ပါ။"
                                        }
                                    }
                                }
                                loadUrl(targetUrl)
                            }
                        },
                        update = { view ->
                            if (view.url != targetUrl && view.url != "about:blank") {
                                view.loadUrl(targetUrl)
                            }
                        }
                    )

                    loadError?.let { error ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().align(Alignment.Center).padding(20.dp),
                            color = Color(0xFF552333),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("ဖွင့်မရသေးပါ", color = Color(0xFFD8B66A), fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(error, color = Color(0xFFFFF8EC), fontSize = 13.sp)
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        loadError = null
                                        isLoading = true
                                        webView?.loadUrl(targetUrl)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD8B66A))
                                ) {
                                    Text("ထပ်ကြိုးစားရန်", color = Color(0xFF35131F))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
