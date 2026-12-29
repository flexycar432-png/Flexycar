package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private data class BrowserTab(
    val id: Long,
    val title: String,
    val url: String
)

private const val DESKTOP_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

/**
 * Real embedded Android WebView browser that stays INSIDE the Cloud PC window.
 * Supports Chrome, Edge, YouTube, Google, Microsoft 365, Steam Web, multi-tabs & Desktop Mode.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun InAppWebBrowser(
    initialUrl: String,
    isDark: Boolean,
    brandAccent: Color
) {
    val chromeBg = if (isDark) Color(0xFF1F2429) else Color(0xFFEDF1F5)
    val addrBg = if (isDark) Color(0xFF121518) else Color.White
    val textPrimary = if (isDark) Color(0xFFF2F4F8) else Color(0xFF1A1D21)
    val textSecondary = if (isDark) Color(0xFF9EA8B3) else Color(0xFF5A6573)
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.10f)

    val tabs = remember(initialUrl) {
        mutableStateListOf(
            BrowserTab(id = 1L, title = tabLabelForUrl(initialUrl), url = initialUrl)
        )
    }
    var activeTabId by remember(initialUrl) { mutableStateOf(1L) }
    var nextTabId by remember { mutableStateOf(2L) }
    var addressText by remember(initialUrl) { mutableStateOf(initialUrl) }
    var loadingProgress by remember { mutableIntStateOf(0) }
    var desktopMode by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    fun navigateTo(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        val resolved = when {
            trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${Uri.encode(trimmed)}"
        }
        addressText = resolved
        val idx = tabs.indexOfFirst { it.id == activeTabId }
        if (idx >= 0) tabs[idx] = tabs[idx].copy(url = resolved, title = tabLabelForUrl(resolved))
        webViewRef?.loadUrl(resolved)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    val quickBookmarks = remember {
        listOf(
            "Google" to "https://www.google.com/",
            "YouTube" to "https://m.youtube.com/",
            "Office 365" to "https://www.office.com/",
            "Steam" to "https://store.steampowered.com/",
            "VS Code" to "https://vscode.dev/",
            "Wikipedia" to "https://en.wikipedia.org/"
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(chromeBg)) {
        // Multi-tab strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { tab ->
                val selected = tab.id == activeTabId
                Surface(
                    shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp),
                    color = if (selected) addrBg else Color.Transparent,
                    border = if (selected) BorderStroke(0.8.dp, dividerColor) else null,
                    modifier = Modifier.clickable {
                        activeTabId = tab.id
                        addressText = tab.url
                        webViewRef?.loadUrl(tab.url)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            tab.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (tabs.size > 1) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close tab",
                                tint = textSecondary,
                                modifier = Modifier
                                    .size(12.dp)
                                    .clickable {
                                        val idx = tabs.indexOfFirst { it.id == tab.id }
                                        if (idx >= 0) {
                                            tabs.removeAt(idx)
                                            if (activeTabId == tab.id) {
                                                val fallback = tabs.last()
                                                activeTabId = fallback.id
                                                addressText = fallback.url
                                                webViewRef?.loadUrl(fallback.url)
                                            }
                                        }
                                    }
                            )
                        }
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Transparent,
                modifier = Modifier.clickable {
                    val newId = nextTabId++
                    val newTab = BrowserTab(newId, "Google", "https://www.google.com/")
                    tabs.add(newTab)
                    activeTabId = newId
                    addressText = newTab.url
                    webViewRef?.loadUrl(newTab.url)
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "New tab", tint = textPrimary, modifier = Modifier.padding(4.dp).size(16.dp))
            }
        }

        // Address bar + navigation controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(addrBg)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = { webViewRef?.goBack() },
                enabled = canGoBack,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = if (canGoBack) textPrimary else textSecondary.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
            }
            IconButton(
                onClick = { webViewRef?.goForward() },
                enabled = canGoForward,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward", tint = if (canGoForward) textPrimary else textSecondary.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
            }
            IconButton(
                onClick = { webViewRef?.reload() },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = textPrimary, modifier = Modifier.size(16.dp))
            }
            IconButton(
                onClick = { navigateTo(initialUrl) },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Home, contentDescription = "Home", tint = textPrimary, modifier = Modifier.size(16.dp))
            }
            Surface(
                modifier = Modifier.weight(1f).height(30.dp),
                shape = RoundedCornerShape(999.dp),
                color = chromeBg,
                border = BorderStroke(1.dp, dividerColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = textPrimary, fontSize = 11.sp),
                        cursorBrush = SolidColor(brandAccent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { navigateTo(addressText) }),
                        modifier = Modifier.weight(1f).testTag("pc_browser_url")
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (desktopMode) brandAccent.copy(alpha = 0.18f) else chromeBg,
                border = BorderStroke(0.8.dp, if (desktopMode) brandAccent else dividerColor),
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .clickable {
                        desktopMode = !desktopMode
                        webViewRef?.let { wv ->
                            wv.settings.userAgentString = if (desktopMode) DESKTOP_UA else null
                            wv.settings.useWideViewPort = desktopMode
                            wv.settings.loadWithOverviewMode = desktopMode
                            wv.reload()
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.DesktopWindows, contentDescription = "Desktop mode", tint = if (desktopMode) brandAccent else textSecondary, modifier = Modifier.size(13.dp))
                    Text("PC", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (desktopMode) brandAccent else textSecondary)
                }
            }
        }

        // Bookmarks bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(addrBg)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            quickBookmarks.forEach { (label, url) ->
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { navigateTo(url) }
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }

        if (loadingProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadingProgress / 100f },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = brandAccent
            )
        }

        // Real Embedded WebView (ALL navigation stays strictly INSIDE the Cloud PC window!)
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadingProgress = newProgress
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                if (!title.isNullOrBlank()) {
                                    val idx = tabs.indexOfFirst { it.id == activeTabId }
                                    if (idx >= 0) tabs[idx] = tabs[idx].copy(title = title.take(16))
                                }
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val u = request?.url?.toString() ?: return false
                                return if (u.startsWith("http://") || u.startsWith("https://")) {
                                    false // Load inside this WebView window!
                                } else {
                                    true // Block external app redirects so user stays inside Cloud PC
                                }
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                if (url != null) addressText = url
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                if (url != null) addressText = url
                                loadingProgress = 100
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: android.webkit.RenderProcessGoneDetail?
                            ): Boolean {
                                loadingProgress = 100
                                return true
                            }
                        }
                        webViewRef = this
                        loadUrl(initialUrl)
                    }
                }
            )
        }
    }
}

private fun tabLabelForUrl(url: String): String = when {
    url.contains("youtube", true) -> "YouTube"
    url.contains("office", true) -> "Office 365"
    url.contains("steampowered", true) -> "Steam"
    url.contains("google", true) -> "Google"
    url.contains("vscode", true) -> "VS Code"
    else -> "New Tab"
}
