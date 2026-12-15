package com.deploydulupulangnanti.batterycutness

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri

internal const val PrivacyUrl = "https://seandyadryan.github.io/battery-cutness-overload/"
internal const val SupportAddress = "seandyadryan2@gmail.com"

class MainActivity : ComponentActivity() {
    private val battery = mutableStateOf(BatteryReading())
    private val preferences by lazy { getSharedPreferences("studio", MODE_PRIVATE) }
    private var resumed = false
    private var applyOnResume = false
    private val overlaySettings = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (Settings.canDrawOverlays(this)) {
            applyOnResume = true
            applyPendingOverlay()
        }
    }
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private val updates = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) battery.value = BatteryReading.from(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0x00000000, 0x00000000),
            navigationBarStyle = SystemBarStyle.light(0x00000000, 0xFF6B4456.toInt())
        )
        setContent {
            val overlayVisible = BatteryOverlayService.visible.value
            LaunchedEffect(overlayVisible) {
                if (overlayVisible && resumed) offerNotificationPermission()
            }
            StudioApp(
                battery = battery.value,
                preferences = preferences,
                overlayVisible = overlayVisible,
                overlayAllowed = { Settings.canDrawOverlays(this) },
                requestOverlayPermission = ::openOverlaySettings,
                startOverlay = ::startOverlay,
                stopOverlay = { stopService(Intent(this, BatteryOverlayService::class.java)) },
                openPrivacy = { openExternal(PrivacyUrl, Intent.ACTION_VIEW) },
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
        resumed = true
        applyPendingOverlay()
        if (BatteryOverlayService.visible.value) offerNotificationPermission()
    }

    override fun onPause() {
        resumed = false
        super.onPause()
    }

    override fun onStop() {
        unregisterReceiver(updates)
        super.onStop()
    }

    private fun openOverlaySettings() {
        val screen = Settings.ACTION_MANAGE_OVERLAY_PERMISSION
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                overlaySettings.launch(Intent(screen))
            } else {
                overlaySettings.launch(Intent(screen, "package:$packageName".toUri()))
            }
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.overlay_permission_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private fun applyPendingOverlay() {
        if (!resumed || !applyOnResume) return
        applyOnResume = false
        startOverlay()
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) return
        try {
            ContextCompat.startForegroundService(this, Intent(this, BatteryOverlayService::class.java))
        } catch (_: IllegalStateException) {
            Toast.makeText(this, R.string.overlay_unavailable, Toast.LENGTH_LONG).show()
            return
        } catch (_: SecurityException) {
            Toast.makeText(this, R.string.overlay_unavailable, Toast.LENGTH_LONG).show()
            return
        }
    }

    private fun offerNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            !preferences.getBoolean("askedIndicatorNotifications", false)
        ) {
            preferences.edit { putBoolean("askedIndicatorNotifications", true) }
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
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
