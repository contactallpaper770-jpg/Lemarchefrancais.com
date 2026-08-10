package com.example.ui.screens

import android.app.Activity
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfig
import com.example.ui.components.ExitConfirmDialog
import com.example.ui.components.FrenchMarketWebView
import com.example.ui.components.OfflineErrorOverlay
import com.example.ui.components.SplashOverlay
import com.example.ui.theme.FrenchGold
import com.example.ui.theme.FrenchNavy
import com.example.ui.theme.FrenchRed
import com.example.utils.AppLanguage
import com.example.utils.LocaleHelper
import com.example.utils.NetworkMonitor
import com.example.utils.UrlHandler
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val activity = context as? Activity

    // Network status monitoring
    val networkMonitor = remember { NetworkMonitor(context) }
    val isOnline by networkMonitor.isOnline.collectAsState()

    DisposableEffect(networkMonitor) {
        networkMonitor.startMonitoring()
        onDispose { networkMonitor.stopMonitoring() }
    }

    // Language state
    var currentLanguage by remember { mutableStateOf(LocaleHelper.getSelectedLanguage(context)) }
    val isRtl = remember(currentLanguage) { LocaleHelper.isRtl(context) }
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Target URL
    var currentUrl by remember(currentLanguage) {
        mutableStateOf(LocaleHelper.buildLocalizedUrl(AppConfig.BASE_URL, context))
    }

    // WebView reference & states
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webProgress by remember { mutableIntStateOf(0) }
    var pageTitle by remember { mutableStateOf(AppConfig.APP_NAME) }
    var isPageLoading by remember { mutableStateOf(true) }
    var hasLoadError by remember { mutableStateOf(false) }

    // Splash overlay timer
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1200)
        showSplash = false
    }

    // Dialogs & Menus
    var showExitDialog by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    // Handle back button presses
    BackHandler {
        val webView = webViewRef
        if (webView != null && webView.canGoBack()) {
            webView.goBack()
        } else {
            showExitDialog = true
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = stringResource(id = R.string.app_name),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (pageTitle.isNotBlank() && pageTitle != "about:blank") pageTitle else AppConfig.APP_NAME,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        if (webViewRef?.canGoBack() == true) {
                            IconButton(onClick = { webViewRef?.goBack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retour",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    actions = {
                        // WhatsApp shortcut
                        IconButton(onClick = { UrlHandler.openWhatsAppDirect(context) }) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_menu_send),
                                contentDescription = "WhatsApp",
                                tint = FrenchGold
                            )
                        }

                        // Language selector
                        Box {
                            IconButton(onClick = { showLanguageMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Langue",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = showLanguageMenu,
                                onDismissRequest = { showLanguageMenu = false }
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = lang.label,
                                                fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showLanguageMenu = false
                                            currentLanguage = lang
                                            LocaleHelper.setSelectedLanguage(context, lang)
                                            val newUrl = LocaleHelper.buildLocalizedUrl(AppConfig.BASE_URL, context)
                                            currentUrl = newUrl
                                            webViewRef?.loadUrl(newUrl)
                                        }
                                    )
                                }
                            }
                        }

                        // Refresh button
                        IconButton(onClick = {
                            hasLoadError = false
                            webViewRef?.reload()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualiser",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = FrenchNavy
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = FrenchNavy,
                    contentColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {
                            hasLoadError = false
                            val homeUrl = LocaleHelper.buildLocalizedUrl(AppConfig.BASE_URL, context)
                            currentUrl = homeUrl
                            webViewRef?.loadUrl(homeUrl)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = stringResource(id = R.string.nav_home)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.nav_home), color = Color.White) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FrenchRed,
                            selectedTextColor = Color.White,
                            indicatorColor = FrenchNavy.copy(alpha = 0.5f)
                        )
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            hasLoadError = false
                            val cartUrl = LocaleHelper.buildLocalizedUrl(AppConfig.CART_URL, context)
                            webViewRef?.loadUrl(cartUrl)
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = stringResource(id = R.string.nav_cart)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.nav_cart), color = Color.White) },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = Color.White.copy(alpha = 0.8f),
                            unselectedTextColor = Color.White.copy(alpha = 0.8f)
                        )
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = { UrlHandler.openWhatsAppDirect(context) },
                        icon = {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_menu_send),
                                contentDescription = "WhatsApp"
                            )
                        },
                        label = { Text(text = "WhatsApp", color = FrenchGold) },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = FrenchGold,
                            unselectedTextColor = FrenchGold
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (isPageLoading && webProgress < 100) {
                        LinearProgressIndicator(
                            progress = { webProgress / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = FrenchRed,
                            trackColor = FrenchNavy.copy(alpha = 0.2f),
                        )
                    }

                    FrenchMarketWebView(
                        url = currentUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onWebViewCreated = { webViewRef = it },
                        onProgressChange = { progress ->
                            webProgress = progress
                            isPageLoading = progress < 100
                        },
                        onTitleChange = { title ->
                            pageTitle = title
                        },
                        onPageStarted = {
                            isPageLoading = true
                            hasLoadError = false
                        },
                        onPageFinished = {
                            isPageLoading = false
                        },
                        onErrorReceived = {
                            hasLoadError = true
                        }
                    )
                }

                // Error / Offline Screen Overlay
                if (!isOnline || hasLoadError) {
                    OfflineErrorOverlay(
                        isOfflineMode = !isOnline,
                        onRetry = {
                            hasLoadError = false
                            if (networkMonitor.checkInitialConnectivity()) {
                                webViewRef?.reload()
                            }
                        }
                    )
                }

                // Animated Splash Screen Overlay
                AnimatedVisibility(
                    visible = showSplash,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SplashOverlay()
                }

                // Exit Confirmation Dialog
                if (showExitDialog) {
                    ExitConfirmDialog(
                        onDismiss = { showExitDialog = false },
                        onConfirm = {
                            showExitDialog = false
                            activity?.finish()
                        }
                    )
                }
            }
        }
    }
}
