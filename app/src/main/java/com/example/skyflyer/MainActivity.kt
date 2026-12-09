package com.example.skyflyer

import android.app.Activity
import android.content.pm.ActivityInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.Surface
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.webkit.WebViewAssetLoader
import java.util.Locale
import kotlin.math.sqrt

class MainActivity : Activity(), SensorEventListener {
    private lateinit var web: WebView
    private lateinit var sm: SensorManager
    private val g = FloatArray(3)
    private var primed = false
    private var lastSent = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= 28) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            addJavascriptInterface(object {
                @JavascriptInterface fun token(): String = BuildConfig.CESIUM_ION_TOKEN
            }, "Native")
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest) =
                    loader.shouldInterceptRequest(r.url)
            }
            loadUrl("https://appassets.androidplatform.net/assets/index.html")
        }
        setContentView(web)
        sm = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume(); web.onResume()
        sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_GAME)
    }

    override fun onPause() {
        sm.unregisterListener(this); web.onPause(); super.onPause()
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        web.evaluateJavascript("window.onBack?onBack():false") { if (it != "true") finish() }
    }

    @Suppress("DEPRECATION")
    override fun onSensorChanged(e: SensorEvent) {
        if (!primed) { for (i in 0..2) g[i] = e.values[i]; primed = true }
        for (i in 0..2) g[i] += 0.15f * (e.values[i] - g[i])
        val now = System.currentTimeMillis()
        if (now - lastSent < 25) return
        lastSent = now
        // Gravity direction in screen axes: right / up / out-of-screen
        val flip = windowManager.defaultDisplay.rotation == Surface.ROTATION_270
        val r = if (flip) g[1] else -g[1]
        val u = if (flip) -g[0] else g[0]
        val n = g[2]
        val len = sqrt(r * r + u * u + n * n).coerceAtLeast(0.001f)
        web.evaluateJavascript(String.format(Locale.US, "window.setGrav&&setGrav(%.3f,%.3f,%.3f)", r / len, u / len, n / len), null)
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}
}
