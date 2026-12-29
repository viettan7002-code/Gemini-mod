package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Message
import android.util.Base64
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CementBackground
import com.example.ui.theme.CementSurface
import com.example.ui.theme.CementSurfaceDeep
import com.example.ui.theme.CementSurfaceElevated
import com.example.ui.theme.LiquidOrange
import com.example.ui.theme.LiquidOrangeGlow
import com.example.ui.theme.LiquidOrangeSoft
import com.example.ui.theme.NeuHighlightLight
import com.example.ui.theme.NeuShadowDark
import com.example.ui.theme.TextPrimaryLight
import com.example.ui.theme.TextSecondaryMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

private const val MOBILE_CHROME_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.200 Mobile Safari/537.36"

private val IN_APP_GOOGLE_DOMAINS = listOf(
    "gemini.google.com",
    "accounts.google.com",
    "myaccount.google.com",
    "accounts.youtube.com",
    "gds.google.com",
    "ogs.google.com",
    "consent.google.com",
    "workspace.google.com",
    "one.google.com",
    "googleusercontent.com",
    "google.com"
)

@Composable
fun WebViewScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val latestTheme by rememberUpdatedState(uiState.selectedTheme)
    val latestOpacity by rememberUpdatedState(uiState.chatOpacity)

    var mainWebView by remember { mutableStateOf<WebView?>(null) }
    var popupWebView by remember { mutableStateOf<WebView?>(null) }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var pendingPermissionRequest by remember { mutableStateOf<PermissionRequest?>(null) }

    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback == null) return@rememberLauncherForActivityResult

        val uris = if (result.resultCode == Activity.RESULT_OK) {
            extractUrisFromIntent(result.data)
        } else {
            null
        }
        callback.onReceiveValue(uris)
    }

    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grantResults ->
        val request = pendingPermissionRequest
        pendingPermissionRequest = null
        if (request == null) return@rememberLauncherForActivityResult

        val allGranted = grantResults.values.all { it }
        if (allGranted) {
            request.grant(request.resources)
        } else {
            request.deny()
            viewModel.showStatusMessage(context.getString(R.string.permission_denied_audio_camera))
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearStatusMessage()
    }

    // Re-inject CSS immediately whenever the user switches theme or drags the opacity slider
    LaunchedEffect(uiState.selectedTheme, uiState.chatOpacity) {
        mainWebView?.evaluateJavascript(
            ThemeInjector.buildThemeInjectionScript(uiState.selectedTheme, uiState.chatOpacity),
            null
        )
    }

    // Handle system Back navigation cleanly across Quick Menu, OAuth Popup, and WebView history
    BackHandler(enabled = uiState.isMenuOpen || popupWebView != null || mainWebView?.canGoBack() == true) {
        when {
            uiState.isMenuOpen -> viewModel.setMenuOpen(false)
            popupWebView != null -> {
                popupWebView?.destroy()
                popupWebView = null
            }
            mainWebView?.canGoBack() == true -> mainWebView?.goBack()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            CookieManager.getInstance().flush()
            popupWebView?.destroy()
            mainWebView?.destroy()
        }
    }

    fun captureAndSendScreenshot() {
        viewModel.setMenuOpen(false)
        scope.launch {
            delay(260)
            val webView = mainWebView
            if (webView == null || webView.width <= 0 || webView.height <= 0) {
                viewModel.showStatusMessage(context.getString(R.string.screenshot_failed))
                return@launch
            }
            val captureResult = captureWebViewToCache(context, webView)
            if (captureResult == null) {
                viewModel.showStatusMessage(context.getString(R.string.screenshot_failed))
                return@launch
            }
            val (contentUri, base64Png, fileName) = captureResult
            copyUriToClipboard(context, contentUri)
            viewModel.setPendingScreenshotUri(contentUri)

            webView.evaluateJavascript(
                ThemeInjector.buildPasteImageBase64Script(base64Png, fileName)
            ) { jsResult ->
                val cleanResult = jsResult?.replace("\"", "") ?: ""
                if (cleanResult == "PASTED" || cleanResult == "UPLOADED") {
                    viewModel.showStatusMessage(context.getString(R.string.screenshot_ready_toast))
                } else {
                    viewModel.showStatusMessage(context.getString(R.string.screenshot_clipboard_only))
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CementBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Main Gemini WebView
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("gemini_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    configureGeminiWebView(this)

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val targetUri = request?.url ?: return false
                            val scheme = targetUri.scheme?.lowercase() ?: ""
                            if (scheme != "http" && scheme != "https") {
                                openExternalUri(ctx, targetUri)
                                return true
                            }
                            return if (isAllowedInAppHost(targetUri.host)) {
                                false
                            } else {
                                openExternalUri(ctx, targetUri)
                                true
                            }
                        }

                        override fun onPageStarted(
                            view: WebView?,
                            url: String?,
                            favicon: Bitmap?
                        ) {
                            super.onPageStarted(view, url, favicon)
                            viewModel.updateLoadingState(isLoading = true, progress = 15, url = url)
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            CookieManager.getInstance().flush()
                            viewModel.updateLoadingState(isLoading = false, progress = 100, url = url)
                            view?.evaluateJavascript(
                                ThemeInjector.buildThemeInjectionScript(latestTheme, latestOpacity),
                                null
                            )
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            super.onProgressChanged(view, newProgress)
                            viewModel.updateLoadingState(
                                isLoading = newProgress < 100,
                                progress = newProgress
                            )
                        }

                        override fun onPermissionRequest(request: PermissionRequest?) {
                            if (request == null) return
                            val requiredAndroidPerms = mutableListOf<String>()
                            request.resources.forEach { res ->
                                when (res) {
                                    PermissionRequest.RESOURCE_AUDIO_CAPTURE ->
                                        requiredAndroidPerms.add(Manifest.permission.RECORD_AUDIO)
                                    PermissionRequest.RESOURCE_VIDEO_CAPTURE ->
                                        requiredAndroidPerms.add(Manifest.permission.CAMERA)
                                }
                            }
                            if (requiredAndroidPerms.isEmpty()) {
                                request.grant(request.resources)
                                return
                            }
                            val missing = requiredAndroidPerms.filter { perm ->
                                ContextCompat.checkSelfPermission(ctx, perm) != PackageManager.PERMISSION_GRANTED
                            }
                            if (missing.isEmpty()) {
                                request.grant(request.resources)
                            } else {
                                pendingPermissionRequest = request
                                mediaPermissionLauncher.launch(missing.toTypedArray())
                            }
                        }

                        override fun onShowFileChooser(
                            webView: WebView?,
                            filePathCallbackParam: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?
                        ): Boolean {
                            filePathCallback?.onReceiveValue(null)
                            filePathCallback = filePathCallbackParam

                            val intent = buildSafeDocumentPickerIntent(fileChooserParams)
                            return try {
                                fileChooserLauncher.launch(intent)
                                true
                            } catch (_: Exception) {
                                filePathCallback = null
                                false
                            }
                        }

                        override fun onCreateWindow(
                            view: WebView?,
                            isDialog: Boolean,
                            isUserGesture: Boolean,
                            resultMsg: Message?
                        ): Boolean {
                            val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                            val childWebView = WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                configureGeminiWebView(this)
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(v: WebView?, url: String?) {
                                        super.onPageFinished(v, url)
                                        CookieManager.getInstance().flush()
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        v: WebView?,
                                        req: WebResourceRequest?
                                    ): Boolean {
                                        val uri = req?.url ?: return false
                                        if (uri.host?.contains("gemini.google.com") == true) {
                                            mainWebView?.loadUrl(uri.toString())
                                            popupWebView?.destroy()
                                            popupWebView = null
                                            return true
                                        }
                                        return false
                                    }
                                }
                                webChromeClient = object : WebChromeClient() {
                                    override fun onCloseWindow(window: WebView?) {
                                        CookieManager.getInstance().flush()
                                        popupWebView?.destroy()
                                        popupWebView = null
                                    }
                                }
                            }
                            popupWebView = childWebView
                            transport.webView = childWebView
                            resultMsg.sendToTarget()
                            return true
                        }

                        override fun onCloseWindow(window: WebView?) {
                            CookieManager.getInstance().flush()
                            popupWebView?.destroy()
                            popupWebView = null
                        }
                    }

                    mainWebView = this
                    loadUrl(AppUiState.GEMINI_APP_URL)
                }
            }
        )

        // Subtle Orange Liquid Glass Top Loading Indicator
        AnimatedVisibility(
            visible = uiState.isLoading && uiState.loadingProgress in 1..99,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            LinearProgressIndicator(
                progress = { uiState.loadingProgress / 100f },
                color = LiquidOrange,
                trackColor = CementSurfaceDeep.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
            )
        }

        // Quick Floating Pill after Screenshot Capture
        AnimatedVisibility(
            visible = uiState.pendingScreenshotUri != null && !uiState.isMenuOpen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 72.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CementSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, LiquidOrange),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = null,
                        tint = LiquidOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            val pendingUri = uiState.pendingScreenshotUri
                            if (pendingUri != null) {
                                copyUriToClipboard(context, pendingUri)
                                scope.launch {
                                    val encoded = readUriAsBase64(context, pendingUri)
                                    if (encoded != null) {
                                        mainWebView?.evaluateJavascript(
                                            ThemeInjector.buildPasteImageBase64Script(
                                                encoded,
                                                "anh_chup_man_hinh.png"
                                            ),
                                            null
                                        )
                                    }
                                    viewModel.setPendingScreenshotUri(null)
                                    viewModel.showStatusMessage(
                                        context.getString(R.string.screenshot_ready_toast)
                                    )
                                }
                            }
                        },
                        modifier = Modifier.testTag("attach_captured_screenshot_button")
                    ) {
                        Text(
                            text = stringResource(R.string.attach_screenshot_pill),
                            color = LiquidOrangeSoft,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    TextButton(
                        onClick = { viewModel.setPendingScreenshotUri(null) },
                        modifier = Modifier.testTag("dismiss_screenshot_pill_button")
                    ) {
                        Text(
                            text = stringResource(R.string.dismiss_pill),
                            color = TextSecondaryMuted,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Draggable Floating Action Orb (Cement Neumorphism + Liquid Orange Ring)
        if (popupWebView == null) {
            DraggableFloatingOrb(
                xFraction = uiState.orbXFraction,
                yFraction = uiState.orbYFraction,
                onDragFinished = { xFrac, yFrac ->
                    viewModel.updateOrbPosition(xFrac, yFrac)
                },
                onClick = { viewModel.setMenuOpen(true) }
            )
        }

        // In-App Google OAuth Popup Window Overlay
        val activePopup = popupWebView
        if (activePopup != null) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("google_oauth_popup_overlay"),
                color = CementBackground
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CementSurface)
                            .border(
                                width = 1.dp,
                                color = LiquidOrange.copy(alpha = 0.45f)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = LiquidOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.oauth_popup_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryLight
                            )
                        }
                        IconButton(
                            onClick = {
                                CookieManager.getInstance().flush()
                                popupWebView?.destroy()
                                popupWebView = null
                            },
                            modifier = Modifier.testTag("close_oauth_popup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_close),
                                tint = TextPrimaryLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { activePopup }
                    )
                }
            }
        }

        // Snackbar Feedback Host
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) { snackbarData ->
            Snackbar(
                snackbarData = snackbarData,
                containerColor = CementSurfaceElevated,
                contentColor = TextPrimaryLight,
                actionColor = LiquidOrange,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }

    // Quick Glass Menu Bottom Sheet
    if (uiState.isMenuOpen) {
        QuickMenuSheet(
            uiState = uiState,
            onDismiss = { viewModel.setMenuOpen(false) },
            onNewChat = {
                mainWebView?.loadUrl(AppUiState.GEMINI_APP_URL)
            },
            onCaptureScreenshot = { captureAndSendScreenshot() },
            onReloadPage = {
                mainWebView?.reload()
            },
            onSelectPrompt = { prompt ->
                mainWebView?.evaluateJavascript(
                    ThemeInjector.buildInsertPromptScript(prompt.content),
                    null
                )
                viewModel.showStatusMessage(
                    context.getString(R.string.prompt_inserted, prompt.title)
                )
            },
            onAddPrompt = { title, content ->
                viewModel.addCustomPrompt(title, content)
            },
            onDeletePrompt = { id ->
                viewModel.deleteCustomPrompt(id)
            },
            onSelectTheme = { theme ->
                viewModel.selectTheme(theme)
            },
            onOpacityChange = { opacity ->
                viewModel.updateChatOpacity(opacity)
            },
            onSelectAlias = { alias ->
                val switched = viewModel.switchAppAlias(alias)
                if (switched) {
                    val labelRes = when (alias) {
                        AppAliasOption.CEMENT_ORANGE -> R.string.alias_cement_name
                        AppAliasOption.COSMIC_GLASS -> R.string.alias_cosmic_name
                        AppAliasOption.MINIMAL -> R.string.alias_minimal_name
                    }
                    viewModel.showStatusMessage(
                        context.getString(R.string.alias_switched_hint, context.getString(labelRes))
                    )
                }
            }
        )
    }
}

@Composable
private fun DraggableFloatingOrb(
    xFraction: Float,
    yFraction: Float,
    onDragFinished: (Float, Float) -> Unit,
    onClick: () -> Unit
) {
    val orbSize = 56.dp
    val edgeMargin = 12.dp
    val density = LocalDensity.current
    val orbDesc = stringResource(R.string.orb_content_description)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val orbSizePx = with(density) { orbSize.toPx() }
        val marginPx = with(density) { edgeMargin.toPx() }

        val minX = marginPx
        val maxX = (maxWidthPx - orbSizePx - marginPx).coerceAtLeast(minX)
        val minY = marginPx
        val maxY = (maxHeightPx - orbSizePx - marginPx).coerceAtLeast(minY)

        var offsetX by remember(maxWidthPx) {
            mutableFloatStateOf(minX + (maxX - minX) * xFraction)
        }
        var offsetY by remember(maxHeightPx) {
            mutableFloatStateOf(minY + (maxY - minY) * yFraction)
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .size(orbSize)
                .pointerInput(maxWidthPx, maxHeightPx) {
                    detectDragGestures(
                        onDragEnd = {
                            val newXFrac = if (maxX > minX) (offsetX - minX) / (maxX - minX) else 0.9f
                            val newYFrac = if (maxY > minY) (offsetY - minY) / (maxY - minY) else 0.7f
                            onDragFinished(newXFrac, newYFrac)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(minX, maxX)
                            offsetY = (offsetY + dragAmount.y).coerceIn(minY, maxY)
                        }
                    )
                }
                .drawBehind {
                    drawCircle(
                        color = NeuHighlightLight,
                        radius = size.minDimension / 2f,
                        center = Offset(center.x - 2.dp.toPx(), center.y - 2.dp.toPx())
                    )
                    drawCircle(
                        color = NeuShadowDark,
                        radius = size.minDimension / 2f,
                        center = Offset(center.x + 3.dp.toPx(), center.y + 4.dp.toPx())
                    )
                    drawCircle(
                        color = LiquidOrangeGlow.copy(alpha = 0.25f),
                        radius = (size.minDimension / 2f) + 3.dp.toPx(),
                        center = center
                    )
                }
                .shadow(elevation = 10.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CementSurfaceElevated.copy(alpha = 0.94f),
                            CementBackground.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(LiquidOrange, LiquidOrangeSoft, LiquidOrange)
                    ),
                    shape = CircleShape
                )
                .semantics {
                    contentDescription = orbDesc
                }
                .clickable(
                    role = Role.Button,
                    onClick = onClick
                )
                .testTag("floating_action_orb"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = LiquidOrange,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun configureGeminiWebView(webView: WebView) {
    webView.setBackgroundColor(android.graphics.Color.parseColor("#2B2E33"))
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        allowFileAccess = true
        allowContentAccess = true
        mediaPlaybackRequiresUserGesture = false
        javaScriptCanOpenWindowsAutomatically = true
        setSupportMultipleWindows(true)
        loadWithOverviewMode = true
        useWideViewPort = true
        builtInZoomControls = false
        displayZoomControls = false
        cacheMode = WebSettings.LOAD_DEFAULT
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        userAgentString = MOBILE_CHROME_USER_AGENT
    }

    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(webView, true)
    cookieManager.flush()
}

private fun isAllowedInAppHost(host: String?): Boolean {
    if (host.isNullOrBlank()) return false
    val lower = host.lowercase()
    return IN_APP_GOOGLE_DOMAINS.any { domain ->
        lower == domain || lower.endsWith(".$domain")
    }
}

private fun openExternalUri(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // No external app available to handle this URI
    }
}

private fun buildSafeDocumentPickerIntent(params: WebChromeClient.FileChooserParams?): Intent {
    val acceptTypes = params?.acceptTypes
        ?.filter { it.isNotBlank() }
        ?.toTypedArray()
        ?.takeIf { it.isNotEmpty() }

    val openDocIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = if (acceptTypes != null && acceptTypes.size == 1) acceptTypes[0] else "*/*"
        if (acceptTypes != null && acceptTypes.size > 1) {
            putExtra(Intent.EXTRA_MIME_TYPES, acceptTypes)
        }
        val allowMultiple = params?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple)
    }
    return Intent.createChooser(openDocIntent, "Chọn ảnh hoặc tệp tải lên Gemini")
}

private fun extractUrisFromIntent(data: Intent?): Array<Uri>? {
    if (data == null) return null
    val clipData = data.clipData
    if (clipData != null && clipData.itemCount > 0) {
        return Array(clipData.itemCount) { index ->
            clipData.getItemAt(index).uri
        }
    }
    val singleUri = data.data
    return if (singleUri != null) arrayOf(singleUri) else null
}

private suspend fun captureWebViewToCache(
    context: Context,
    webView: WebView
): Triple<Uri, String, String>? {
    val bitmap = try {
        Bitmap.createBitmap(webView.width, webView.height, Bitmap.Config.ARGB_8888).also { bmp ->
            val canvas = Canvas(bmp)
            webView.draw(canvas)
        }
    } catch (_: Exception) {
        return null
    }

    return withContext(Dispatchers.IO) {
        try {
            val screenshotsDir = File(context.cacheDir, "screenshots").apply { mkdirs() }
            val fileName = "gemini_capture_${System.currentTimeMillis()}.png"
            val outputFile = File(screenshotsDir, fileName)

            val byteStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, byteStream)
            val pngBytes = byteStream.toByteArray()
            bitmap.recycle()

            FileOutputStream(outputFile).use { fos ->
                fos.write(pngBytes)
                fos.flush()
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outputFile
            )
            val base64 = Base64.encodeToString(pngBytes, Base64.NO_WRAP)
            Triple(contentUri, base64, fileName)
        } catch (_: Exception) {
            bitmap.recycle()
            null
        }
    }
}

private suspend fun readUriAsBase64(context: Context, uri: Uri): String? {
    return withContext(Dispatchers.IO) {
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            bytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }
        } catch (_: Exception) {
            null
        }
    }
}

private fun copyUriToClipboard(context: Context, uri: Uri) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val clip = ClipData.newUri(context.contentResolver, "Ảnh chụp màn hình Gemini", uri)
    clipboard.setPrimaryClip(clip)
}
