package com.deploydulupulangnanti.batterycutness

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.compose.runtime.mutableStateOf

internal const val PrivacyUrl = "https://seandyadryan.github.io/battery-cutness-overload/"
internal const val SupportAddress = "seandyadryan2@gmail.com"

internal data class BatteryReading(val level: Int? = null, val plugged: Boolean = false, val label: String = "Reading battery")

class MainActivity : ComponentActivity() {
    private val battery = mutableStateOf(BatteryReading())
    private val updates = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) updateBattery(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0x00000000, 0x00000000),
            navigationBarStyle = SystemBarStyle.light(0x00000000, 0xFF6B4456.toInt())
        )
        val prefs = getSharedPreferences("studio", MODE_PRIVATE)
        setContent {
            StudioApp(
                battery = battery.value,
                preferences = prefs,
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
        current?.let(::updateBattery)
    }

    override fun onStop() {
        unregisterReceiver(updates)
        super.onStop()
    }

    private fun updateBattery(intent: Intent) {
        val raw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0)
        val percent = if (raw >= 0 && scale > 0) ((raw * 100.0 / scale) + 0.5).toInt().coerceIn(0, 100) else null
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val power = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        val label = when {
            percent == null -> "Battery unavailable"
            power && status == BatteryManager.BATTERY_STATUS_FULL -> "Fully charged"
            power && status == BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            power -> "Plugged in"
            else -> "Unplugged"
        }
        battery.value = BatteryReading(percent, power, label)
    }

    private fun openExternal(url: String, action: String) {
        try {
            startActivity(Intent(action, url.toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, url.removePrefix("mailto:"), Toast.LENGTH_LONG).show()
        }
    }
}
