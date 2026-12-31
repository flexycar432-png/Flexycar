package com.example.ui.win11cloud

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private val Win11Azure = Color(0xFF00A4EF)
private val Win11DeepSurface = Color(0xFF07111F)
private val Win11Border = Color(0xFF1F3858)
private val Win11Muted = Color(0xFF9BB2CE)

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun Windows11RemoteDesktopView(
    streamUrl: String?,
    status: Win11ConnectionStatus,
    statusMessage: String,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    onDisconnect: () -> Unit,
    onUploadClick: () -> Unit,
    onOpenWindowsAppRdp: () -> Unit,
    onOpenSetupTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeUrl = streamUrl?.takeIf { isValidHttpUrl(it) }

    if (safeUrl == null) {
        Win11UnconnectedViewport(
            status = status,
            statusMessage = statusMessage,
            onOpenSetupTab = onOpenSetupTab,
            onOpenWindowsAppRdp = onOpenWindowsAppRdp,
            modifier = modifier
        )
        return
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(safeUrl) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                clearHistory()
                destroy()
            }
            webViewRef = null
        }
    }

    Surface(
        modifier = modifier,
        shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp),
        color = Win11DeepSurface,
        border = if (isFullscreen) null else BorderStroke(1.dp, Win11Border)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Stream Control Toolbar (all touch targets >= 48.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B192C))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.DesktopWindows,
                    contentDescription = "Active Windows 11 remote stream",
                    tint = Win11Azure,
                    modifier = Modifier
                        .padding(start = 4.dp, end = 6.dp)
                        .size(18.dp)
                )
                Text(
                    text = safeUrl.substringAfter("://").substringBefore("/"),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        loadError = null
                        webViewRef?.reload()
                    },
                    modifier = Modifier.testTag("win11_stream_reload_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reload remote desktop stream",
                        tint = Win11Muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onUploadClick,
                    modifier = Modifier.testTag("win11_stream_upload_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Upload,
                        contentDescription = "Upload file to Windows VM",
                        tint = Win11Muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenWindowsAppRdp,
                    modifier = Modifier.testTag("win11_stream_rdp_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Open Microsoft Windows App RDP",
                        tint = Win11Azure,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("win11_stream_fullscreen_btn")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onDisconnect,
                    modifier = Modifier.testTag("win11_stream_disconnect_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LinkOff,
                        contentDescription = "Disconnect remote desktop",
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = Win11Azure,
                    trackColor = Color(0xFF13263E)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("win11_remote_desktop_webview"),
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            isFocusable = true
                            isFocusableInTouchMode = true
                            setOnTouchListener { v, event ->
                                if (event.action == MotionEvent.ACTION_DOWN) {
                                    v.requestFocus()
                                }
                                false
                            }
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                allowFileAccess = false
                                allowContentAccess = false
                                setSupportMultipleWindows(false)
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                builtInZoomControls = true
                                displayZoomControls = false
                                mediaPlaybackRequiresUserGesture = false
                                userAgentString =
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    isLoading = newProgress < 100
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val scheme = request?.url?.scheme?.lowercase() ?: return true
                                    return scheme != "https" && scheme != "http"
                                }

                                override fun onPageStarted(
                                    view: WebView?,
                                    url: String?,
                                    favicon: Bitmap?
                                ) {
                                    isLoading = true
                                    loadError = null
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        loadError = error?.description?.toString()
                                            ?: "Unable to reach remote desktop stream."
                                    }
                                }
                            }
                            webViewRef = this
                            loadUrl(safeUrl)
                        }
                    },
                    update = { webView ->
                        if (webView.url != safeUrl && loadError == null) {
                            webView.loadUrl(safeUrl)
                        }
                    }
                )

                if (loadError != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Win11DeepSurface.copy(alpha = 0.95f))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DesktopWindows,
                            contentDescription = "Stream connection error",
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Remote Desktop Stream Unreachable",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = loadError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Win11Muted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = {
                                loadError = null
                                webViewRef?.reload()
                            }) {
                                Text("Retry")
                            }
                            Button(
                                onClick = onOpenWindowsAppRdp,
                                colors = ButtonDefaults.buttonColors(containerColor = Win11Azure)
                            ) {
                                Text("Use Windows App")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Win11UnconnectedViewport(
    status: Win11ConnectionStatus,
    statusMessage: String,
    onOpenSetupTab: () -> Unit,
    onOpenWindowsAppRdp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Win11DeepSurface,
        border = BorderStroke(1.dp, Win11Border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0C1E35), Color(0xFF07111F))
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (status == Win11ConnectionStatus.CONNECTING) {
                    CircularProgressIndicator(
                        color = Win11Azure,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Win11Azure.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Win11Azure.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DesktopWindows,
                            contentDescription = "Windows 11 remote desktop viewport",
                            tint = Win11Azure,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(30.dp)
                        )
                    }
                }

                Text(
                    text = when (status) {
                        Win11ConnectionStatus.SETUP_REQUIRED -> "Real Windows 11 VM Setup Required"
                        Win11ConnectionStatus.CONNECTING -> "Connecting to Windows 11 VM..."
                        Win11ConnectionStatus.ONLINE -> "VM Online — No HTML5 Stream URL"
                        Win11ConnectionStatus.OFFLINE -> "Remote Desktop Disconnected"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Win11Muted,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = "Security notice",
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "No simulated desktop • Tailscale + NLA required",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF86EFAC)
                    )
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenSetupTab,
                        colors = ButtonDefaults.buttonColors(containerColor = Win11Azure),
                        modifier = Modifier.testTag("win11_viewport_setup_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Configure Backend")
                    }
                    OutlinedButton(
                        onClick = onOpenWindowsAppRdp,
                        border = BorderStroke(1.dp, Win11Border),
                        modifier = Modifier.testTag("win11_viewport_rdp_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Windows App", color = Color.White)
                    }
                }
            }
        }
    }
}
