package com.virtualkage.app.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import android.widget.Toast

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWindow() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("virtualkage_browser", 0) }
    var address by remember { mutableStateOf("https://www.google.com") }
    var page by remember { mutableStateOf("https://www.google.com") }
    var webView by remember { mutableStateOf<WebView?>(null) }
    val webViewHolder = remember { arrayOfNulls<WebView>(1) }
    var progress by remember { mutableIntStateOf(0) }
    var bookmarks by remember { mutableStateOf(prefs.getStringSet("bookmarks", emptySet())?.toList()?.sorted().orEmpty()) }
    var history by remember { mutableStateOf(prefs.getString("history", "")?.split('\n')?.filter { it.isNotBlank() }?.take(20).orEmpty()) }

    fun navigate(raw: String) {
        val input = raw.trim()
        if (input.isBlank()) return
        val target = when {
            input.startsWith("https://", true) || input.startsWith("http://", true) -> input
            input.contains('.') && !input.contains(' ') -> "https://$input"
            else -> "https://www.google.com/search?q=${UriEncoder.encode(input)}"
        }
        address = target
        page = target
        webView?.loadUrl(target)
    }

    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = address, onValueChange = { address = it },
                modifier = Modifier.weight(1f), singleLine = true,
                placeholder = { Text("Endereço ou pesquisa") }
            )
            Button(onClick = { navigate(address) }) { Text("Ir") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TextButton(onClick = { if (webView?.canGoBack() == true) webView?.goBack() }) { Text("Voltar") }
            TextButton(onClick = { if (webView?.canGoForward() == true) webView?.goForward() }) { Text("Avançar") }
            TextButton(onClick = { webView?.reload() }) { Text("Atualizar") }
            TextButton(onClick = {
                val current = webView?.url ?: page
                val updated = (bookmarks + current).distinct().take(30)
                bookmarks = updated
                prefs.edit().putStringSet("bookmarks", updated.toSet()).apply()
                Toast.makeText(context, "Favorito salvo", Toast.LENGTH_SHORT).show()
            }) { Text("☆ Salvar") }
        }
        if (progress in 1..99) LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
        if (bookmarks.isNotEmpty()) {
            Text("Favoritos", color = Color.LightGray, fontSize = 11.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                items(bookmarks) { saved ->
                    AssistChip(onClick = { navigate(saved) }, label = { Text(saved.removePrefix("https://").take(24), maxLines = 1) })
                }
            }
        }
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = {
                WebView(it).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = false
                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            address = url
                        }
                        override fun onPageFinished(view: WebView, url: String) {
                            address = url
                            page = url
                            val updated = (listOf(url) + history).distinct().take(20)
                            history = updated
                            prefs.edit().putString("history", updated.joinToString("\n")).apply()
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView, newProgress: Int) { progress = newProgress }
                    }
                    loadUrl(page)
                    webView = this
                    webViewHolder[0] = this
                }
            },
            update = { webView = it; webViewHolder[0] = it }
        )
        if (history.isNotEmpty()) {
            Text("Recentes", color = Color.LightGray, fontSize = 11.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(history.take(8)) { recent ->
                    AssistChip(onClick = { navigate(recent) }, label = { Text(recent.removePrefix("https://").take(22), maxLines = 1) })
                }
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { webViewHolder[0]?.let { it.stopLoading(); it.destroy() }; webViewHolder[0] = null }
    }
}

private object UriEncoder {
    fun encode(value: String): String = java.net.URLEncoder.encode(value, Charsets.UTF_8.name())
}
