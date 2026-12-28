package com.playzone.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(23, 70, 109)
        window.navigationBarColor = Color.BLACK

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(245, 247, 251))
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.loadsImagesAutomatically = true
            settings.setSupportZoom(false)

            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                    android.util.Log.d("PLAY_ZONE_WEB", consoleMessage.message())
                    return true
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        val safeDescription = error.description.toString()
                            .replace("&", "&amp;")
                            .replace("<", "&lt;")
                            .replace(">", "&gt;")
                        val message = """
                            <html><meta name="viewport" content="width=device-width,initial-scale=1">
                            <body style="font-family:sans-serif;background:#f5f7fb;color:#173b57;padding:28px;text-align:center">
                            <h2>PLAY ZONE</h2><p>تعذر فتح صفحة التطبيق.</p>
                            <p style="font-size:12px;color:#7891a5">$safeDescription</p>
                            <button onclick="location.reload()" style="padding:12px 20px;background:#438cc5;color:white;border:0;border-radius:10px">إعادة المحاولة</button>
                            </body></html>
                        """.trimIndent()
                        view.loadDataWithBaseURL(
                            "file:///android_asset/",
                            message,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                }
            }
        }

        setContentView(webView)
        // Always start from the bundled local page, avoiding restoration of a stale blank WebView.
        webView.loadUrl("file:///android_asset/index.html")
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
