package com.deploydulupulangnanti.batterycutness

import android.app.AppOpsManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.input.InputManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

class BatteryOverlayService : Service() {
    companion object {
        private const val ChannelId = "battery_companion"
        private const val NotificationId = 10
        private const val Hide = "com.deploydulupulangnanti.batterycutness.HIDE_INDICATOR"
        internal val visible = mutableStateOf(false)
    }

    private val preferences by lazy { getSharedPreferences("studio", MODE_PRIVATE) }
    @Suppress("DEPRECATION")
    private val windowType = if (Build.VERSION.SDK_INT >= 26) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else WindowManager.LayoutParams.TYPE_PHONE
    private val windowContext by lazy {
        if (Build.VERSION.SDK_INT < 30) return@lazy this
        val display = getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY) ?: return@lazy this
        createDisplayContext(display).createWindowContext(windowType, null)
    }
    private val windowManager by lazy { windowContext.getSystemService(WindowManager::class.java) }
    private val operations by lazy { getSystemService(AppOpsManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val permissionWatcher = AppOpsManager.OnOpChangedListener { _, _ ->
        handler.post { if (!Settings.canDrawOverlays(this)) stopSelf() }
    }
    private val preferenceWatcher = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "selected" || key == "motion") updateIndicator()
    }
    private val updates = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) reading = BatteryReading.from(intent)
            updateIndicator()
        }
    }

    private var indicator: BatteryOverlayView? = null
    private var reading = BatteryReading()
    private var foregroundStarted = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == Hide || !Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (foregroundStarted) return START_NOT_STICKY

        try {
            showForegroundNotification()
        } catch (_: SecurityException) {
            showOverlayError()
            return START_NOT_STICKY
        }
        foregroundStarted = true
        // Acknowledge the foreground start before attaching a window or registering observers.
        handler.post(::attachIndicator)
        return START_NOT_STICKY
    }

    private fun attachIndicator() {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        val overlay = BatteryOverlayView(windowContext)
        try {
            windowManager.addView(overlay, overlayLayout())
        } catch (_: SecurityException) {
            showOverlayError()
            return
        } catch (_: WindowManager.BadTokenException) {
            showOverlayError()
            return
        } catch (_: WindowManager.InvalidDisplayException) {
            showOverlayError()
            return
        }

        indicator = overlay
        preferences.registerOnSharedPreferenceChangeListener(preferenceWatcher)
        operations.startWatchingMode(AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW, packageName, permissionWatcher)
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val initial = ContextCompat.registerReceiver(this, updates, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        if (initial?.action == Intent.ACTION_BATTERY_CHANGED) reading = BatteryReading.from(initial)
        updateIndicator()
        visible.value = true
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        indicator?.let { view ->
            unregisterReceiver(updates)
            operations.stopWatchingMode(permissionWatcher)
            preferences.unregisterOnSharedPreferenceChangeListener(preferenceWatcher)
            try {
                windowManager.removeViewImmediate(view)
            } catch (_: IllegalArgumentException) {
                // Android may already have removed the window after revoking its permission.
            }
        }
        indicator = null
        visible.value = false
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun updateIndicator() {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        val chosen = preferences.getString("selected", "mochi")
        val mascot = mascots.firstOrNull { it.id == chosen } ?: mascots.first()
        indicator?.update(
            mascot,
            reading,
            preferences.getBoolean("motion", true),
            getSystemService(PowerManager::class.java).isInteractive
        )
    }

    private fun overlayLayout(): WindowManager.LayoutParams {
        val density = windowContext.resources.displayMetrics.density
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            (TopStripHeightDp * density).roundToInt(),
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            alpha = if (Build.VERSION.SDK_INT >= 31) {
                minOf(0.78f, getSystemService(InputManager::class.java).maximumObscuringOpacityForTouch)
            } else 0.78f
            if (Build.VERSION.SDK_INT >= 30) {
                setFitInsetsTypes(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            }
            title = "Battery Cuteness Top Strip"
        }
    }

    private fun showForegroundNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(ChannelId, getString(R.string.overlay_channel), NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        val hide = PendingIntent.getService(
            this, 1, Intent(this, BatteryOverlayService::class.java).setAction(Hide), PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, ChannelId)
            .setSmallIcon(R.drawable.ic_battery_indicator)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_body))
            .setContentIntent(open)
            .addAction(0, getString(R.string.overlay_hide), hide)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, NotificationId, notification, type)
    }

    private fun showOverlayError() {
        Toast.makeText(this, R.string.overlay_unavailable, Toast.LENGTH_LONG).show()
        stopSelf()
    }
}
