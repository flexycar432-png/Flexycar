package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PhoneAndroid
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val DESKTOP_CHROME_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

/**
 * Full-screen landscape in-app WebView player for REAL official cloud gaming services
 * (GeForce NOW / OpenNOW web, Xbox Cloud Gaming, JioGamesCloud, Boosteroid, Amazon Luna, Shadow PC).
 * Persists cookies & DOM storage so the user's own account stays signed in on this device.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CloudWebPlayerScreen(
    url: String,
    serverName: String,
    serverRegion: String,
    onOpenExternal: () -> Unit,
    onOpenOpenNowApp: (() -> Unit)? = null,
    onOpenThreeAApp: (() -> Unit)? = null,
    onOpenWeChat: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isGeForceOrOpenNow = serverName.contains("GeForce NOW", ignoreCase = true) ||
        serverName.contains("OpenNOW", ignoreCase = true) ||
        url.contains("geforcenow.com", ignoreCase = true)
    val isThreeA = serverName.contains("3A", ignoreCase = true) ||
        url.contains("3ayx.net", ignoreCase = true)
    val gameTitleHint = remember(serverName) {
        serverName.substringAfter("•", "").trim()
    }
    val primary = when {
        isThreeA -> Color(0xFFB5F22B)
        isGeForceOrOpenNow -> Color(0xFF76B900)
        else -> MaterialTheme.colorScheme.primary
    }

    DisposableEffect(context) {
        val activity = context.findWebActivity()
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = prevOrientation
        }
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var desktopMode by remember { mutableStateOf(true) }
    var barExpanded by remember { mutableStateOf(true) }
    var loadingProgress by remember { mutableFloatStateOf(0f) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf(url) }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { CookieManager.getInstance().flush() }
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .displayCutoutPadding()
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.BLACK)

                    // Persist cookies & login sessions so the user stays signed into their own cloud account
                    val cookieManager = CookieManager.getInstance()
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        javaScriptCanOpenWindowsAutomatically = true
                        setSupportMultipleWindows(false)
                        cacheMode = WebSettings.LOAD_DEFAULT
                        userAgentString = if (desktopMode) DESKTOP_CHROME_UA else WebSettings.getDefaultUserAgent(ctx)
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadingProgress = newProgress / 100f
                            isLoading = newProgress < 100
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean = false

                        override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                            isLoading = true
                            if (!pageUrl.isNullOrBlank()) currentUrl = pageUrl
                            canGoBack = view?.canGoBack() == true
                            canGoForward = view?.canGoForward() == true
                        }

                        override fun onPageFinished(view: WebView?, pageUrl: String?) {
                            isLoading = false
                            if (!pageUrl.isNullOrBlank()) currentUrl = pageUrl
                            canGoBack = view?.canGoBack() == true
                            canGoForward = view?.canGoForward() == true
                            runCatching { CookieManager.getInstance().flush() }
                        }

                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: android.webkit.RenderProcessGoneDetail?
                        ): Boolean {
                            isLoading = false
                            return true
                        }
                    }
                    loadUrl(url)
                    webViewRef = this
                }
            },
            update = { wv ->
                val targetUa = if (desktopMode) DESKTOP_CHROME_UA else WebSettings.getDefaultUserAgent(context)
                if (wv.settings.userAgentString != targetUa) {
                    wv.settings.userAgentString = targetUa
                    wv.reload()
                }
            }
        )

        // Thin loading progress strip
        if (isLoading) {
            LinearProgressIndicator(
                progress = { loadingProgress.coerceIn(0.05f, 1f) },
                color = primary,
                trackColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter)
            )
        }

        // Collapsible floating cloud player toolbar
        AnimatedVisibility(
            visible = barExpanded,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0E131B).copy(alpha = 0.90f),
                border = BorderStroke(1.dp, primary.copy(alpha = 0.50f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { webViewRef?.goBack() },
                        enabled = canGoBack,
                        modifier = Modifier.testTag("cloud_web_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = if (canGoBack) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { webViewRef?.goForward() },
                        enabled = canGoForward
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (canGoForward) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.testTag("cloud_web_reload")
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Reload",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = serverName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (serverRegion.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = primary.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = serverRegion,
                                        color = primary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = currentUrl,
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Quick copy game title helper inside GeForce NOW / OpenNOW
                    if (isGeForceOrOpenNow && gameTitleHint.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = primary.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(gameTitleHint))
                                    Toast.makeText(
                                        context,
                                        "Copied \"$gameTitleHint\" — paste in search",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("cloud_web_copy_title")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy game name",
                                    tint = primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    "Copy Game",
                                    color = primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Direct launch into the real OpenNOW Android app when viewing GeForce NOW / OpenNOW
                    if (isGeForceOrOpenNow && onOpenOpenNowApp != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF14532D).copy(alpha = 0.85f),
                            border = BorderStroke(0.8.dp, Color(0xFF4ADE80)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenOpenNowApp)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("cloud_web_open_opennow")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Cloud,
                                    contentDescription = "Open OpenNOW App",
                                    tint = Color(0xFFDCFCE7),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    "OpenNOW App",
                                    color = Color(0xFFDCFCE7),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Direct launch into real 3A云游 app or WeChat when viewing 3ayx.net
                    if (isThreeA && onOpenWeChat != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF064E3B).copy(alpha = 0.9f),
                            border = BorderStroke(0.8.dp, Color(0xFF07C160)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenWeChat)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("cloud_web_open_wechat")
                        ) {
                            Text(
                                "WeChat",
                                color = Color(0xFFBBF7D0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (isThreeA && onOpenThreeAApp != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1F3308).copy(alpha = 0.92f),
                            border = BorderStroke(0.8.dp, Color(0xFFB5F22B)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenThreeAApp)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("cloud_web_open_3a")
                        ) {
                            Text(
                                "3A App",
                                color = Color(0xFFB5F22B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Desktop / Mobile UA switch
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (desktopMode) primary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { desktopMode = !desktopMode }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("cloud_web_ua_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                if (desktopMode) Icons.Rounded.Computer else Icons.Rounded.PhoneAndroid,
                                contentDescription = "Toggle Desktop Mode",
                                tint = if (desktopMode) primary else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                if (desktopMode) "PC" else "Mobile",
                                color = if (desktopMode) primary else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenExternal,
                        modifier = Modifier.testTag("cloud_web_external")
                    ) {
                        Icon(
                            Icons.Rounded.OpenInBrowser,
                            contentDescription = "Open in Browser",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { barExpanded = false },
                        modifier = Modifier.testTag("cloud_web_collapse")
                    ) {
                        Icon(
                            Icons.Rounded.ExpandLess,
                            contentDescription = "Hide bar",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("cloud_web_exit")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Exit player",
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Tiny pill to restore top bar when collapsed
        if (!barExpanded) {
            Surface(
                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                color = Color(0xFF0E131B).copy(alpha = 0.78f),
                border = BorderStroke(0.8.dp, primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                    .clickable { barExpanded = true }
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("cloud_web_expand")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.ExpandMore,
                        contentDescription = "Show toolbar",
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        serverName,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private tailrec fun Context.findWebActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findWebActivity()
    else -> null
}
