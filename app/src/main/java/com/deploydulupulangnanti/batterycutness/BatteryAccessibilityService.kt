package com.deploydulupulangnanti.batterycutness

import android.annotation.SuppressLint
import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlin.math.roundToInt

class BatteryAccessibilityService : AccessibilityService() {
    companion object {
        internal const val StripRequested = "accessibilityStripRequested"
        internal const val DisclosureAccepted = "accessibilityDisclosureAccepted"
        internal const val CompactBadge = "compactBadge"
        internal const val RightGap = "badgeRightGapDp"
        internal val supportsBadge = Build.VERSION.SDK_INT >= 30
        internal val visible = mutableStateOf(false)
        internal val usingBadge = mutableStateOf(false)
        internal val belowBar = mutableStateOf(false)
    }

    private val preferences by lazy { getSharedPreferences("studio", MODE_PRIVATE) }
    private val windows by lazy { getSystemService(WINDOW_SERVICE) as WindowManager }
    private val power by lazy { getSystemService(PowerManager::class.java) }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private var connected = false
    private var strip: BatteryOverlayView? = null
    private var reading = BatteryReading()

    private val syncStrip = Runnable {
        if (connected && preferences.getBoolean(DisclosureAccepted, false) &&
            preferences.getBoolean(StripRequested, false)
        ) {
            if (strip == null) attachStrip() else refreshLayout()
            updateStrip()
        } else {
            detachStrip()
        }
    }
    private val preferenceWatcher = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == StripRequested || key == "selected" || key == "motion" ||
            key == CompactBadge || key == RightGap
        ) scheduleSync()
    }
    private val updates = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (strip == null) return
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> reading = BatteryReading.current(context) ?: BatteryReading.from(intent)
                Intent.ACTION_POWER_CONNECTED -> {
                    reading = BatteryReading.current(context) ?: reading
                    if (!reading.plugged) reading = reading.copy(plugged = true)
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    reading = BatteryReading.current(context) ?: reading
                    if (reading.plugged) reading = reading.copy(plugged = false)
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT, Intent.ACTION_TIME_TICK -> {
                    reading = BatteryReading.current(context) ?: reading
                }
            }
            updateStrip()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        connected = true
        preferences.registerOnSharedPreferenceChangeListener(preferenceWatcher)
        scheduleSync()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        disconnect()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        disconnect()
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshLayout()
    }

    private fun refreshLayout() {
        strip?.let { windows.updateViewLayout(it, stripLayout(it)) }
    }

    private fun scheduleSync() {
        handler.removeCallbacks(syncStrip)
        handler.post(syncStrip)
    }

    private fun attachStrip() {
        val view = BatteryOverlayView(this).apply { visibility = View.INVISIBLE }
        try {
            windows.addView(view, stripLayout(view))
        } catch (_: WindowManager.BadTokenException) {
            reportUnavailable()
            return
        } catch (_: WindowManager.InvalidDisplayException) {
            reportUnavailable()
            return
        } catch (_: SecurityException) {
            reportUnavailable()
            return
        }
        strip = view
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(this, updates, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        reading = BatteryReading.current(this) ?: BatteryReading()
    }

    @SuppressLint("RtlHardcoded") // The badge stays on the physical right in both layout directions.
    private fun stripLayout(view: BatteryOverlayView): WindowManager.LayoutParams {
        val density = resources.displayMetrics.density
        val barHeight = statusBarOffset()
        val badge = if (Build.VERSION.SDK_INT >= 30 && preferences.getBoolean(CompactBadge, true)) {
            val metrics = windows.currentWindowMetrics
            val insets = metrics.windowInsets
            val obstacles = buildList {
                insets.displayCutout?.boundingRects?.forEach {
                    if (it.top < barHeight && !it.isEmpty) add(it.left until it.right)
                }
                if (Build.VERSION.SDK_INT >= 31) {
                    val privacy = insets.privacyIndicatorBounds
                    if (privacy != null && !privacy.isEmpty) {
                        add(privacy.left until privacy.right)
                    } else {
                        // System UI may not have published the privacy chip bounds yet.
                        add((metrics.bounds.width() - (64 * density).roundToInt()) until metrics.bounds.width())
                    }
                }
            }
            val rightInset = insets.getInsetsIgnoringVisibility(
                WindowInsets.Type.displayCutout() or WindowInsets.Type.navigationBars()
            ).right
            placeBadge(metrics.bounds.width(), barHeight, density, obstacles,
                preferences.getInt(RightGap, DefaultRightGapDp), rightInset)
        } else null
        view.compact = badge != null
        usingBadge.value = view.compact
        belowBar.value = badge != null && badge.offsetY >= barHeight
        return WindowManager.LayoutParams(
            badge?.width ?: WindowManager.LayoutParams.MATCH_PARENT,
            badge?.height ?: (TopStripHeightDp * density).roundToInt(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.RIGHT
            x = badge?.rightGap ?: 0
            y = badge?.offsetY ?: barHeight
            alpha = if (badge != null) 1f else 0.78f
            if (Build.VERSION.SDK_INT >= 30) {
                if (badge != null) {
                    flags = flags or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    setFitInsetsTypes(0)
                } else {
                    setFitInsetsTypes(WindowInsets.Type.displayCutout() or WindowInsets.Type.navigationBars())
                    setFitInsetsSides(WindowInsets.Side.LEFT or WindowInsets.Side.RIGHT)
                }
            }
            title = "Battery Cuteness Top Strip"
        }
    }

    @SuppressLint("DiscouragedApi")
    private fun statusBarOffset(): Int {
        val reportedTop = if (Build.VERSION.SDK_INT >= 30) {
            windows.currentWindowMetrics.windowInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.statusBars() or WindowInsets.Type.displayCutout()
            ).top
        } else 0
        // Accessibility overlays sit above the status bar and may receive no status-bar inset.
        val barHeightId = resources.getIdentifier("status_bar_height", "dimen", "android")
        val barHeight = if (barHeightId != 0) resources.getDimensionPixelSize(barHeightId)
            else (24 * resources.displayMetrics.density).roundToInt()
        return maxOf(reportedTop, barHeight)
    }

    private fun updateStrip() {
        val view = strip ?: return
        val show = power.isInteractive && !keyguard.isKeyguardLocked
        val selected = preferences.getString("selected", "mochi")
        val mascot = mascots.firstOrNull { it.id == selected } ?: mascots.first()
        view.update(mascot, reading, preferences.getBoolean("motion", true), show)
        view.visibility = if (show) View.VISIBLE else View.INVISIBLE
        visible.value = show
    }

    private fun detachStrip() {
        val view = strip ?: return
        strip = null
        unregisterReceiver(updates)
        try {
            windows.removeViewImmediate(view)
        } catch (_: IllegalArgumentException) {
            // Android may have removed the window while disabling the service.
        }
        visible.value = false
        usingBadge.value = false
        belowBar.value = false
    }

    private fun disconnect() {
        if (connected) preferences.unregisterOnSharedPreferenceChangeListener(preferenceWatcher)
        connected = false
        handler.removeCallbacks(syncStrip)
        detachStrip()
    }

    private fun reportUnavailable() {
        preferences.edit { putBoolean(StripRequested, false) }
        Toast.makeText(this, R.string.overlay_unavailable, Toast.LENGTH_LONG).show()
    }
}
