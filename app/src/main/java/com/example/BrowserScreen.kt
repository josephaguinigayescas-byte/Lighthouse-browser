package com.example

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen() {
    var url by remember { mutableStateOf("https://www.google.com") }
    var inputUrl by remember { mutableStateOf("https://www.google.com") }
    var webView: WebView? by remember { mutableStateOf(null) }
    
    var showTrackpad by remember { mutableStateOf(false) }
    var showGamepad by remember { mutableStateOf(false) }
    var showExtensions by remember { mutableStateOf(false) }

    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    
    var trackpadOffset by remember { mutableStateOf(IntOffset.Zero) }
    var cursorPosition by remember { mutableStateOf(IntOffset(500, 500)) }

    // Extension States
    var darkReaderEnabled by remember { mutableStateOf(false) }
    var adBlockerEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = inputUrl,
                        onValueChange = { inputUrl = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(25.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                var finalUrl = inputUrl
                                if (!finalUrl.startsWith("http://") && !finalUrl.startsWith("https://")) {
                                    finalUrl = "https://$finalUrl"
                                }
                                url = finalUrl
                                webView?.loadUrl(url)
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go")
                            }
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { webView?.goBack() }, enabled = canGoBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { webView?.reload() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reload")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(
                actions = {
                    IconButton(onClick = { showTrackpad = !showTrackpad }) {
                        Icon(Icons.Filled.TouchApp, contentDescription = "Trackpad", tint = if (showTrackpad) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                    }
                    IconButton(onClick = { showGamepad = !showGamepad }) {
                        Icon(Icons.Filled.VideogameAsset, contentDescription = "Gamepad", tint = if (showGamepad) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { showExtensions = true }) {
                        Icon(Icons.Filled.Extension, contentDescription = "Extensions", tint = if (darkReaderEnabled || adBlockerEnabled) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            BrowserWebView(
                url = url,
                darkReaderEnabled = darkReaderEnabled,
                adBlockerEnabled = adBlockerEnabled,
                onWebViewCreated = { wv -> webView = wv },
                onPageStarted = { canGoBack = webView?.canGoBack() == true; canGoForward = webView?.canGoForward() == true },
                onPageFinished = {
                    inputUrl = it
                    canGoBack = webView?.canGoBack() == true
                    canGoForward = webView?.canGoForward() == true
                }
            )
            
            // Cursor Overlay
            if (showTrackpad) {
                // Mouse Cursor pointer
                Icon(
                    imageVector = Icons.Filled.NearMe,
                    contentDescription = "Cursor",
                    modifier = Modifier
                        .offset { cursorPosition }
                        .size(24.dp),
                    tint = Color.Black
                )
                
                // Trackpad Surface
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .offset { trackpadOffset }
                        .size(200.dp, 150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.DarkGray.copy(alpha = 0.8f))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { /* Optional: Send mouse down? No, just move */ },
                                onDragEnd = { /* ... */ }
                            ) { change, dragAmount ->
                                change.consume()
                                cursorPosition = IntOffset(
                                    x = (cursorPosition.x + dragAmount.x.toInt()).coerceIn(0, 1500), 
                                    y = (cursorPosition.y + dragAmount.y.toInt()).coerceIn(0, 2500)
                                )
                                // Inject mousemove
                                webView?.evaluateJavascript("simulateMouseEvent('mousemove', ${cursorPosition.x}, ${cursorPosition.y});", null)
                            }
                        }
                ) {
                    // Trackpad Click button
                    IconButton(
                        onClick = {
                            webView?.evaluateJavascript("simulateMouseEvent('mousedown', ${cursorPosition.x}, ${cursorPosition.y});", null)
                            webView?.evaluateJavascript("simulateMouseEvent('mouseup', ${cursorPosition.x}, ${cursorPosition.y});", null)
                            webView?.evaluateJavascript("simulateMouseEvent('click', ${cursorPosition.x}, ${cursorPosition.y});", null)
                        },
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Icon(Icons.Filled.AdsClick, contentDescription = "Click", tint = Color.White)
                    }
                    
                    // Move trackpad handle
                    Box(modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(40.dp)
                        .background(Color.Gray.copy(alpha = 0.5f))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                trackpadOffset = IntOffset(
                                    x = trackpadOffset.x + dragAmount.x.toInt(),
                                    y = trackpadOffset.y + dragAmount.y.toInt()
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Filled.DragIndicator, contentDescription = "Move Trackpad", tint = Color.White, modifier = Modifier.align(Alignment.Center))
                    }
                }
            }

            if (showGamepad) {
                GamepadOverlay(
                    webView = webView,
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                )
            }
        }

        if (showExtensions) {
            ModalBottomSheet(onDismissRequest = { showExtensions = false }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Extensions (Chromium Style)", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ListItem(
                        headlineContent = { Text("Dark Reader") },
                        supportingContent = { Text("Inverts colors for a dark theme on all websites.") },
                        trailingContent = {
                            Switch(
                                checked = darkReaderEnabled,
                                onCheckedChange = { 
                                    darkReaderEnabled = it 
                                    webView?.reload() // Reload to apply/remove script
                                }
                            )
                        },
                        leadingContent = { Icon(Icons.Filled.DarkMode, contentDescription = null) }
                    )
                    
                    ListItem(
                        headlineContent = { Text("AdBlocker (Basic)") },
                        supportingContent = { Text("Blocks common ad scripts from loading.") },
                        trailingContent = {
                            Switch(
                                checked = adBlockerEnabled,
                                onCheckedChange = { 
                                    adBlockerEnabled = it
                                    webView?.reload()
                                }
                            )
                        },
                        leadingContent = { Icon(Icons.Filled.Block, contentDescription = null) }
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun GamepadOverlay(webView: WebView?, modifier: Modifier = Modifier) {
    var gamepadOffset by remember { mutableStateOf(IntOffset.Zero) }
    
    Box(
        modifier = modifier
            .offset { gamepadOffset }
            .clip(RoundedCornerShape(24.dp))
            .background(Color.DarkGray.copy(alpha = 0.8f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // D-Pad
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GameButton(Icons.Filled.KeyboardArrowUp, "ArrowUp", 38, webView)
                Row {
                    GameButton(Icons.Filled.KeyboardArrowLeft, "ArrowLeft", 37, webView)
                    Spacer(Modifier.size(48.dp)) // Move handle can go here
                    GameButton(Icons.Filled.KeyboardArrowRight, "ArrowRight", 39, webView)
                }
                GameButton(Icons.Filled.KeyboardArrowDown, "ArrowDown", 40, webView)
            }
            
            Spacer(modifier = Modifier.width(32.dp))
            
            // Action Buttons
            Column {
                Row {
                    GameTextButton("X", "x", 88, webView)
                    Spacer(Modifier.size(8.dp))
                    GameTextButton("Y", "y", 89, webView)
                }
                Spacer(Modifier.size(8.dp))
                Row {
                    GameTextButton("A", "a", 65, webView)
                    Spacer(Modifier.size(8.dp))
                    GameTextButton("B", "b", 66, webView)
                }
                Spacer(Modifier.size(8.dp))
                GameTextButton("SPACE", " ", 32, webView)
            }
        }
    }
}

@Composable
fun GameButton(icon: androidx.compose.ui.graphics.vector.ImageVector, key: String, keyCode: Int, webView: WebView?) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .background(if (pressed) Color.White.copy(0.7f) else Color.Gray.copy(0.5f), CircleShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val isPressed = event.changes.any { it.pressed }
                        if (isPressed != pressed) {
                            pressed = isPressed
                            if (isPressed) {
                                webView?.evaluateJavascript("simulateKeyEvent('keydown', $keyCode, '$key');", null)
                            } else {
                                webView?.evaluateJavascript("simulateKeyEvent('keyup', $keyCode, '$key');", null)
                            }
                        }
                    }
                }
            }
    ) {
        Icon(icon, contentDescription = key, tint = if (pressed) Color.Black else Color.White)
    }
}

@Composable
fun GameTextButton(text: String, key: String, keyCode: Int, webView: WebView?) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .background(if (pressed) Color.White.copy(0.7f) else Color.Gray.copy(0.5f), CircleShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val isPressed = event.changes.any { it.pressed }
                        if (isPressed != pressed) {
                            pressed = isPressed
                            if (isPressed) {
                                webView?.evaluateJavascript("simulateKeyEvent('keydown', $keyCode, '$key');", null)
                            } else {
                                webView?.evaluateJavascript("simulateKeyEvent('keyup', $keyCode, '$key');", null)
                            }
                        }
                    }
                }
            }
    ) {
        Text(text, color = if (pressed) Color.Black else Color.White)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebView(
    url: String,
    darkReaderEnabled: Boolean = false,
    adBlockerEnabled: Boolean = false,
    onWebViewCreated: (WebView) -> Unit,
    onPageStarted: () -> Unit,
    onPageFinished: (String) -> Unit
) {
    val context = LocalContext.current
    
    AndroidView(
        factory = {
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.setSupportZoom(true)
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        onPageStarted()
                        
                        // Inject helper scripts
                        val js = """
                            function simulateMouseEvent(type, x, y) {
                                var ev = new MouseEvent(type, {
                                    view: window,
                                    bubbles: true,
                                    cancelable: true,
                                    clientX: x,
                                    clientY: y
                                });
                                var el = document.elementFromPoint(x, y);
                                if (el) el.dispatchEvent(ev);
                            }
                            
                            function simulateKeyEvent(type, keyCode, key) {
                                var ev = new KeyboardEvent(type, {
                                    bubbles: true,
                                    cancelable: true,
                                    keyCode: keyCode,
                                    key: key
                                });
                                document.dispatchEvent(ev);
                            }
                        """.trimIndent()
                        view?.evaluateJavascript(js, null)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        url?.let { onPageFinished(it) }
                    }
                }
                webChromeClient = WebChromeClient()
                
                onWebViewCreated(this)
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url && url.isNotEmpty() && !url.contains("javascript:")) {
                webView.loadUrl(url)
            }
            
            if (darkReaderEnabled) {
                val darkJs = """
                    if (!document.getElementById('dark-reader-style')) {
                        var style = document.createElement('style');
                        style.id = 'dark-reader-style';
                        style.innerHTML = 'html { filter: invert(1) hue-rotate(180deg) !important; background: black !important; } img, video, iframe, canvas { filter: invert(1) hue-rotate(180deg) !important; }';
                        document.head.appendChild(style);
                    }
                """.trimIndent()
                webView.evaluateJavascript(darkJs, null)
            } else {
                val removeDarkJs = """
                    var style = document.getElementById('dark-reader-style');
                    if (style) {
                        style.remove();
                    }
                """.trimIndent()
                webView.evaluateJavascript(removeDarkJs, null)
            }

            if (adBlockerEnabled) {
                val blockJs = """
                    var ads = document.querySelectorAll('[id^="google_ads"], [id^="ad-"], .ad, .ads, .ad-banner');
                    ads.forEach(function(ad) { ad.style.display = 'none'; });
                """.trimIndent()
                webView.evaluateJavascript(blockJs, null)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
