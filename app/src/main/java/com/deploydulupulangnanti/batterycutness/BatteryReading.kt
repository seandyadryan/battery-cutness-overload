package com.deploydulupulangnanti.batterycutness

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

internal data class BatteryReading(
    val level: Int? = null,
    val plugged: Boolean = false,
    val label: String = "Reading battery"
) {
    companion object {
        private val batteryFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)

        fun current(context: Context): BatteryReading? = ContextCompat.registerReceiver(
            context, null, batteryFilter, ContextCompat.RECEIVER_NOT_EXPORTED
        )?.let(::from)

        fun from(intent: Intent): BatteryReading {
            val raw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0)
            val percent = if (raw >= 0 && scale > 0) {
                (raw * 100.0 / scale).roundToInt().coerceIn(0, 100)
            } else null
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
            return BatteryReading(percent, plugged, when {
                percent == null -> "Battery unavailable"
                plugged && status == BatteryManager.BATTERY_STATUS_FULL -> "Fully charged"
                plugged && status == BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                plugged -> "Plugged in"
                else -> "Unplugged"
            })
        }
    }
}
