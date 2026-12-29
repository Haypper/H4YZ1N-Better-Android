package com.h4yz1n.h4better
import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var bar: LinearLayout
    private var uaIndex = 0
    private val uas = arrayOf(
        "Mozilla/5.0 (SMART-TV; Linux; Tizen 10.0) AppleWebkit/537.36 (KHTML, like Gecko) SamsungBrowser/9.0 TV Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; Xbox; Xbox One) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1"
    )
    private val uaNames = arrayOf("UA: TV Samsung", "UA: Xbox", "UA: iPhone 14")

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        val root = FrameLayout(this)
        web = WebView(this)
        val s: WebSettings = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.databaseEnabled = true
        s.mediaPlaybackRequiresUserGesture = false
        s.userAgentString = uas[0]
        s.useWideViewPort = true
        s.loadWithOverviewMode = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)
        val better = assets.open("better.js").bufferedReader().readText()
        val identity = assets.open("identity.js").bufferedReader().readText()
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                if (url.contains("xbox.com")) {
                    if (uaIndex == 0) view.evaluateJavascript(identity, null)
                    view.evaluateJavascript(better, null)
                }
            }
            override fun onPageFinished(view: WebView, url: String) {
                if (url.contains("xbox.com")) {
                    if (uaIndex == 0) view.evaluateJavascript(identity, null)
                    view.evaluateJavascript(better, null)
                }
            }
        }
        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setBackgroundColor(Color.argb(200, 8, 12, 10))
        fun btn(label: String, action: () -> Unit): Button {
            val b = Button(this); b.text = label; b.textSize = 11f
            b.setTextColor(Color.rgb(74, 222, 128)); b.setBackgroundColor(Color.TRANSPARENT)
            b.setOnClickListener { action() }; return b
        }
        bar.addView(btn("Play") { web.loadUrl("https://xbox.com/pt-BR/play/") })
        bar.addView(btn("Consoles") { web.loadUrl("https://xbox.com/pt-BR/play/consoles") })
        bar.addView(btn("Recarregar") { web.reload() })
        lateinit var uaBtn: Button
        uaBtn = btn(uaNames[0]) {
            uaIndex = (uaIndex + 1) % uas.size
            web.settings.userAgentString = uas[uaIndex]
            uaBtn.text = uaNames[uaIndex]
            web.reload()
        }
        bar.addView(uaBtn)
        bar.addView(btn("Ocultar") { bar.visibility = View.GONE })
        val lp = FrameLayout.LayoutParams(-2, -2); lp.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        root.addView(bar, lp)
        setContentView(root)
        web.loadUrl("https://xbox.com/pt-BR/play/")
    }
    override fun onBackPressed() {
        if (bar.visibility == View.GONE) { bar.visibility = View.VISIBLE; return }
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
