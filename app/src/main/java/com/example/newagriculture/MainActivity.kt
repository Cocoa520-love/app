package com.example.newagriculture

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private const val LOGIN_URL = "http://ahny.ahlssp.net:81/new-agriculture/#/login"
private const val CASHIER_URL = "http://ahny.ahlssp.net:81/new-agriculture/#/cashier"

class MainActivity : ComponentActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var webView by remember { mutableStateOf<WebView?>(null) }
            var loading by remember { mutableStateOf(true) }
            var errorMessage by remember { mutableStateOf<String?>(null) }
            var canGoBack by remember { mutableStateOf(false) }
            var pageTitle by remember { mutableStateOf("农资大掌柜") }

            BackHandler(enabled = canGoBack) {
                webView?.goBack()
                canGoBack = webView?.canGoBack() == true
            }

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = androidx.compose.ui.graphics.Color(0xFF168B4A),
                    secondary = androidx.compose.ui.graphics.Color(0xFF31B65B)
                )
            ) {
                Scaffold(
                    topBar = {
                        Surface(shadowElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (webView?.canGoBack() == true) webView?.goBack()
                                    },
                                    enabled = canGoBack
                                ) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") }

                                Text(
                                    text = pageTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    webView?.loadUrl(CASHIER_URL)
                                }) { Icon(Icons.Default.Home, contentDescription = "业务首页") }
                                IconButton(onClick = {
                                    errorMessage = null
                                    loading = true
                                    webView?.reload()
                                }) { Icon(Icons.Default.Refresh, contentDescription = "刷新") }
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = true,
                                onClick = { webView?.reload() },
                                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                label = { Text("业务") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { webView?.evaluateJavascript(
                                    "window.scrollTo({top:0,behavior:'smooth'});", null
                                ) },
                                icon = { Text("↑") },
                                label = { Text("回到顶部") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { webView?.loadUrl(LOGIN_URL) },
                                icon = { Text("↪") },
                                label = { Text("重新登录") }
                            )
                        }
                    }
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { context ->
                                WebView(context).apply {
                                    webView = this
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.databaseEnabled = true
                                    settings.loadsImagesAutomatically = true
                                    settings.useWideViewPort = true
                                    settings.loadWithOverviewMode = false
                                    settings.textZoom = 100
                                    settings.javaScriptCanOpenWindowsAutomatically = false
                                    settings.setSupportMultipleWindows(false)
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    settings.builtInZoomControls = false
                                    settings.displayZoomControls = false

                                    webChromeClient = object : WebChromeClient() {
                                        override fun onReceivedTitle(view: WebView?, title: String?) {
                                            pageTitle = title?.takeIf { it.isNotBlank() } ?: "农资大掌柜"
                                        }
                                    }
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            loading = true
                                            errorMessage = null
                                            canGoBack = view?.canGoBack() == true
                                        }
                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            loading = false
                                            canGoBack = view?.canGoBack() == true
                                            // Ask the site to use the device viewport when it has not declared one.
                                            view?.evaluateJavascript(
                                                """
                                                (function() {
                                                  var m=document.querySelector('meta[name="viewport"]');
                                                  if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m);}
                                                  m.content='width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no';
                                                })();
                                                """.trimIndent(), null
                                            )
                                        }
                                        override fun onReceivedError(
                                            view: WebView?, request: WebResourceRequest?, error: WebResourceError?
                                        ) {
                                            if (request?.isForMainFrame == true) {
                                                loading = false
                                                errorMessage = "网页暂时无法加载，请检查网络后重试。"
                                            }
                                        }
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?, request: WebResourceRequest?
                                        ): Boolean {
                                            val uri = request?.url ?: return false
                                            return uri.scheme != "http" && uri.scheme != "https"
                                        }
                                    }
                                    loadUrl(LOGIN_URL)
                                }
                            },
                            update = { webView = it }
                        )

                        if (loading) {
                            CircularProgressIndicator(Modifier.align(Alignment.Center))
                        }
                        errorMessage?.let { message ->
                            Surface(
                                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                tonalElevation = 4.dp,
                                shape = MaterialTheme.shapes.large
                            ) {
                                Column(
                                    Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("网络连接异常", style = MaterialTheme.typography.titleMedium)
                                    Text(message)
                                    Button(onClick = {
                                        errorMessage = null
                                        loading = true
                                        webView?.reload()
                                    }) { Text("重新加载") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
