package com.deploydulupulangnanti.batterycutness

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri

internal const val SupportAddress = "seandyadryan2@gmail.com"

class MainActivity : ComponentActivity() {
    private val battery = mutableStateOf(BatteryReading())
    private val preferences by lazy { getSharedPreferences("studio", MODE_PRIVATE) }
    private var awaitingAccessibilitySettings = false
    private var leftForAccessibilitySettings = false
    private var privacyDialog: AlertDialog? = null
    private val updates = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) battery.value = BatteryReading.from(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        awaitingAccessibilitySettings = savedInstanceState?.getBoolean("awaitingAccessibilitySettings") == true
        leftForAccessibilitySettings = savedInstanceState?.getBoolean("leftForAccessibilitySettings") == true
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0x00000000, 0x00000000),
            navigationBarStyle = SystemBarStyle.light(0x00000000, 0xFF6B4456.toInt())
        )
        setContent {
            StudioApp(
                battery = battery.value,
                preferences = preferences,
                overlayVisible = BatteryAccessibilityService.visible.value,
                overlayAllowed = { disclosureAccepted() && accessibilityEnabled() },
                requestOverlayPermission = ::acceptAccessibilityDisclosure,
                startOverlay = ::showStrip,
                stopOverlay = { preferences.edit { putBoolean(BatteryAccessibilityService.StripRequested, false) } },
                openPrivacy = ::showPrivacyPolicy,
                openSupport = { openExternal("mailto:$SupportAddress", Intent.ACTION_SENDTO) }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        val current = ContextCompat.registerReceiver(
            this, updates, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        if (current?.action == Intent.ACTION_BATTERY_CHANGED) battery.value = BatteryReading.from(current)
    }

    override fun onPostResume() {
        super.onPostResume()
        if (hasWindowFocus()) applyAfterSettings()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyAfterSettings()
    }

    override fun onPause() {
        if (awaitingAccessibilitySettings) leftForAccessibilitySettings = true
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("awaitingAccessibilitySettings", awaitingAccessibilitySettings)
        outState.putBoolean("leftForAccessibilitySettings", leftForAccessibilitySettings)
    }

    override fun onStop() {
        unregisterReceiver(updates)
        super.onStop()
    }

    override fun onDestroy() {
        privacyDialog?.dismiss()
        super.onDestroy()
    }

    private fun disclosureAccepted(): Boolean = preferences.getBoolean(BatteryAccessibilityService.DisclosureAccepted, false)

    private fun acceptAccessibilityDisclosure() {
        preferences.edit { putBoolean(BatteryAccessibilityService.DisclosureAccepted, true) }
        if (accessibilityEnabled()) {
            showStrip()
            return
        }
        try {
            awaitingAccessibilitySettings = true
            leftForAccessibilitySettings = false
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            awaitingAccessibilitySettings = false
            Toast.makeText(this, R.string.overlay_permission_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private fun applyAfterSettings() {
        if (!awaitingAccessibilitySettings || !leftForAccessibilitySettings) return
        awaitingAccessibilitySettings = false
        leftForAccessibilitySettings = false
        showStrip()
    }

    private fun accessibilityEnabled(): Boolean {
        val service = ComponentName(this, BatteryAccessibilityService::class.java)
        return getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { ComponentName.unflattenFromString(it.id) == service }
    }

    private fun showStrip() {
        if (disclosureAccepted() && accessibilityEnabled()) {
            preferences.edit { putBoolean(BatteryAccessibilityService.StripRequested, true) }
        }
    }

    private fun showPrivacyPolicy() {
        val content = assets.open("index.html").bufferedReader().use { it.readText() }
        val page = WebView(this).apply {
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    when (request.url.scheme) {
                        "https" -> openExternal(request.url.toString(), Intent.ACTION_VIEW)
                        "mailto" -> openExternal(request.url.toString(), Intent.ACTION_SENDTO)
                    }
                    return true
                }
            }
            loadDataWithBaseURL(null, content, "text/html", "UTF-8", null)
        }
        privacyDialog = AlertDialog.Builder(this)
            .setView(page)
            .setPositiveButton("Close", null)
            .show().apply {
                setOnDismissListener {
                    page.destroy()
                    privacyDialog = null
                }
            }
    }

    private fun openExternal(url: String, action: String) {
        try {
            startActivity(Intent(action, url.toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, url.removePrefix("mailto:"), Toast.LENGTH_LONG).show()
        }
    }
}
