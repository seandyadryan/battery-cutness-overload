package com.deploydulupulangnanti.batterycutness

import android.content.SharedPreferences
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.edit
import kotlin.math.roundToInt

private enum class Page(val label: String, val icon: Glyph) {
    Battery("Battery", Glyph.Battery), Closet("Collection", Glyph.Grid)
}

private enum class Mode(val label: String, val icon: Glyph) {
    Live("Live", Glyph.Activity), Idle("Unplugged", Glyph.Moon), Power("Charging", Glyph.Bolt)
}

private enum class Glyph { Battery, Grid, Heart, Gear, Bolt, Moon, Activity, Close, Arrow, Check }

@Composable
internal fun StudioApp(
    battery: BatteryReading,
    preferences: SharedPreferences,
    overlayVisible: Boolean,
    overlayAllowed: () -> Boolean,
    requestOverlayPermission: () -> Unit,
    startOverlay: () -> Unit,
    stopOverlay: () -> Unit,
    openPrivacy: () -> Unit,
    openSupport: () -> Unit
) {
    var selectedId by remember { mutableStateOf(preferences.getString("selected", "mochi")) }
    var favorites by remember { mutableStateOf(preferences.getStringSet("favorites", emptySet()).orEmpty().toSet()) }
    var motion by remember { mutableStateOf(preferences.getBoolean("motion", true)) }
    var compact by remember { mutableStateOf(
        BatteryAccessibilityService.supportsBadge && preferences.getBoolean(BatteryAccessibilityService.CompactBadge, true)
    ) }
    var rightGap by remember { mutableStateOf(
        preferences.getInt(BatteryAccessibilityService.RightGap, DefaultRightGapDp)
    ) }
    val topPadding = when {
        !overlayVisible -> 0.dp
        !BatteryAccessibilityService.usingBadge.value -> TopStripHeightDp.dp
        BatteryAccessibilityService.belowBar.value -> 24.dp
        else -> 0.dp
    }
    var page by rememberSaveable { mutableStateOf(Page.Battery) }
    var mode by rememberSaveable { mutableStateOf(Mode.Live) }
    var filter by rememberSaveable { mutableStateOf("All") }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var permissionPrompt by rememberSaveable { mutableStateOf(false) }
    val active = mascots.firstOrNull { it.id == selectedId } ?: mascots.first()
    val preview = mascots.firstOrNull { it.id == opened }
    val previewActive = motion && preview == null && !settings && !permissionPrompt

    fun favorite(id: String) {
        favorites = if (id in favorites) favorites - id else favorites + id
        preferences.edit { putStringSet("favorites", favorites) }
    }

    fun activateOverlay() {
        if (overlayAllowed()) startOverlay() else permissionPrompt = true
    }

    fun toggleOverlay() {
        if (overlayVisible) stopOverlay() else activateOverlay()
    }

    fun selectCompanion(mascot: Mascot) {
        selectedId = mascot.id
        preferences.edit { putString("selected", mascot.id) }
        mode = Mode.Live
        page = Page.Battery
        opened = null
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Accent, onPrimary = Color.White, surface = Paper, onSurface = Ink,
            background = Paper, onBackground = Ink, surfaceVariant = RosePaper, outline = Muted
        )
    ) {
        Surface(color = Paper, modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = topPadding)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Header { settings = true }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    if (maxWidth >= 660.dp) {
                        Row(
                            Modifier.widthIn(max = 1240.dp).fillMaxSize().padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(26.dp)
                        ) {
                            Box(Modifier.weight(0.92f).fillMaxHeight()) {
                                BatteryPage(active, battery, mode, previewActive, overlayVisible, { mode = it },
                                    { opened = active.id }, ::toggleOverlay)
                            }
                            Box(Modifier.weight(1.08f).fillMaxHeight()) {
                                CollectionPage(active.id, favorites, filter, { filter = it }, { opened = it.id })
                            }
                        }
                    } else if (page == Page.Battery) {
                        Box(Modifier.widthIn(max = 510.dp).fillMaxWidth().padding(horizontal = 20.dp)) {
                            BatteryPage(active, battery, mode, previewActive, overlayVisible, { mode = it },
                                { opened = active.id }, ::toggleOverlay)
                        }
                    } else {
                        Box(Modifier.widthIn(max = 570.dp).fillMaxSize().padding(horizontal = 20.dp)) {
                            CollectionPage(active.id, favorites, filter, { filter = it }, { opened = it.id })
                        }
                    }
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 660.dp) BottomTabs(page) { page = it }
                }
            }
        }
        if (preview != null) {
            MascotDialog(preview, active.id != preview.id && !overlayVisible, preview.id in favorites, battery.plugged, motion,
                close = { opened = null }, favorite = { favorite(preview.id) },
                apply = {
                    selectCompanion(preview)
                    activateOverlay()
                }, useInApp = { selectCompanion(preview) })
        }
        if (settings) {
            SettingsDialog(motion, overlayVisible, {
                motion = it
                preferences.edit { putBoolean("motion", it) }
            }, {
                settings = false
                toggleOverlay()
            }, openPrivacy, openSupport, compact, changeCompact = {
                compact = it
                preferences.edit { putBoolean(BatteryAccessibilityService.CompactBadge, it) }
            }, rightGap = rightGap, changeGap = {
                rightGap = it
                preferences.edit { putInt(BatteryAccessibilityService.RightGap, it) }
            }, close = { settings = false })
        }
        if (permissionPrompt) {
            AlertDialog(
                onDismissRequest = { permissionPrompt = false },
                title = { Text("Set up the battery strip") },
                text = {
                    Column(
                        Modifier.heightIn(max = 390.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Battery Cuteness Overload uses the Android AccessibilityService API to show your companion and battery level at the top of the Home screen and over other apps. The full strip also shows local time.")
                        Text("The service does not read or record your screen, track taps, control apps, or collect or share personal data. You can choose Later and use the app without the strip.")
                        Text("1. In Accessibility, open Downloaded apps or Installed apps.")
                        Text("2. Choose Battery Cuteness Overload.")
                        Text("3. Turn the service on and confirm Allow.")
                        Text("4. Return to Battery Cuteness to see the strip.")
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        permissionPrompt = false
                        requestOverlayPermission()
                    }) { Text("Open Accessibility settings") }
                },
                dismissButton = {
                    TextButton(onClick = { permissionPrompt = false }) { Text("Later") }
                }
            )
        }
    }
}

@Composable
private fun Header(settings: () -> Unit) {
    Row(
        Modifier.widthIn(max = 1240.dp).fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 61.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(RosePaper), contentAlignment = Alignment.Center) {
            Symbol(Glyph.Heart, Accent, 21, filled = true)
        }
        Spacer(Modifier.width(10.dp))
        Text("Battery Cuteness", Modifier.weight(1f), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        IconButton(onClick = settings, modifier = Modifier.semantics { contentDescription = "Settings" }) {
            Symbol(Glyph.Gear, Ink, 23)
        }
    }
}

@Composable
private fun BatteryPage(
    mascot: Mascot, battery: BatteryReading, mode: Mode, motion: Boolean, overlayVisible: Boolean,
    selectMode: (Mode) -> Unit, inspect: () -> Unit, toggleOverlay: () -> Unit
) {
    val plugged = when (mode) {
        Mode.Live -> battery.plugged
        Mode.Idle -> false
        Mode.Power -> true
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 10.dp, bottom = 12.dp)) {
        EditorialTitle("Power companion")
        Spacer(Modifier.height(3.dp))
        Text("Your real battery, with a little more joy.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        Hero(mascot, plugged, motion, mode, battery, inspect)
        Spacer(Modifier.height(14.dp))
        Modes(mode, selectMode)
        Spacer(Modifier.height(14.dp))
        BatteryCard(battery)
        Spacer(Modifier.height(7.dp))
        IndicatorControl(overlayVisible, toggleOverlay)
    }
}

@Composable
private fun Hero(mascot: Mascot, plugged: Boolean, motion: Boolean, mode: Mode, battery: BatteryReading, inspect: () -> Unit) {
    val backdrop = if (plugged) Color(0xFFF5C4D6) else Color(0xFFF8DEE6)
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(backdrop)
        .border(1.dp, Color(0xFFDBAABC), RoundedCornerShape(25.dp))) {
        Canvas(Modifier.matchParentSize()) {
            val step = 19.dp.toPx()
            for (row in 1..(size.height / step).toInt()) {
                for (col in 1..(size.width / step).toInt()) {
                    drawCircle(Accent.copy(alpha = .16f), .75.dp.toPx(), Offset(col * step, row * step))
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Capsule(if (mode == Mode.Live) battery.label else "${mode.label} preview", if (plugged) Glyph.Bolt else Glyph.Moon)
                IconButton(onClick = inspect, modifier = Modifier.size(48.dp).clip(CircleShape)
                    .semantics { contentDescription = "Open ${mascot.name}" }) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(Paper.copy(alpha = .82f)),
                        contentAlignment = Alignment.Center) { Symbol(Glyph.Arrow, Ink, 19) }
                }
            }
            MascotArt(mascot, plugged, motion, Modifier.size(183.dp), scenic = true)
            Text(mascot.name, color = Ink, fontFamily = FontFamily.Serif, fontSize = 26.sp, lineHeight = 30.sp)
            Text(mascot.blurb, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            Spacer(Modifier.height(5.dp))
        }
    }
}

@Composable
private fun Modes(selected: Mode, select: (Mode) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFF2E5E2)).padding(3.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Mode.entries.forEach { mode ->
            val tint = if (selected == mode) Accent else Muted
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                    .background(if (selected == mode) Paper else Color.Transparent)
                    .selectable(mode == selected, role = Role.Tab) { select(mode) }
                    .heightIn(min = 48.dp).padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Symbol(mode.icon, tint, 14)
                Spacer(Modifier.width(4.dp))
                Text(mode.label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun BatteryCard(battery: BatteryReading) {
    val shape = RoundedCornerShape(19.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(Color(0xFFFFFCF8)).border(1.dp, Line, shape).padding(13.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Device battery", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(battery.label, color = Muted, fontSize = 12.sp)
            }
            Text(battery.level?.let { "$it%" } ?: "—", color = Accent, fontFamily = FontFamily.Serif, fontSize = 30.sp)
        }
        Spacer(Modifier.height(9.dp))
        Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(RosePaper)) {
            Box(Modifier.fillMaxWidth((battery.level ?: 0) / 100f).height(7.dp).clip(CircleShape).background(Accent))
        }
    }
}

@Composable
private fun IndicatorControl(visible: Boolean, change: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Top battery strip", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(if (visible) "On · follows your live battery" else "Show your companion above other apps",
                color = Muted, fontSize = 12.sp)
        }
        TextButton(onClick = change, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(if (visible) "Hide strip" else "Show strip")
        }
    }
}

@Composable
private fun CollectionPage(
    activeId: String, favorites: Set<String>, filter: String, select: (String) -> Unit, open: (Mascot) -> Unit
) {
    val visible = when (filter) {
        "All" -> mascots
        "Favorites" -> mascots.filter { it.id in favorites }
        else -> mascots.filter { it.family.label == filter }
    }
    Column(Modifier.fillMaxSize().padding(top = 10.dp)) {
        EditorialTitle("The collection")
        Spacer(Modifier.height(3.dp))
        Text("30 pocket-sized companions to make your own.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (listOf("All", "Favorites") + Family.entries.map { it.label }).forEach { category ->
                Box(Modifier.clip(CircleShape).background(if (category == filter) Ink else Color(0xFFF4E7E5))
                    .selectable(category == filter, role = Role.Tab) { select(category) }
                    .heightIn(min = 48.dp).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(category, color = if (category == filter) Color.White else Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        if (visible.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Symbol(Glyph.Heart, Accent, 31)
                    Text("No favorites yet", color = Ink, fontFamily = FontFamily.Serif, fontSize = 26.sp)
                    Text("Open a companion and tap its heart to save it.", color = Muted, fontSize = 13.sp)
                }
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 128.dp), modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 12.dp)
            ) {
                items(visible, key = { it.id }) { mascot ->
                    CollectionCard(mascot, mascot.id == activeId, mascot.id in favorites) { open(mascot) }
                }
            }
        }
    }
}

@Composable
private fun CollectionCard(mascot: Mascot, active: Boolean, favorite: Boolean, open: () -> Unit) {
    val shape = RoundedCornerShape(19.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(Color(0xFFFFFCF7))
        .border(1.dp, if (active) Accent else Line, shape).clickable(role = Role.Button, onClick = open)
        .semantics(mergeDescendants = true) {}.padding(5.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.29f).clip(RoundedCornerShape(15.dp)).background(mascot.paper)) {
            MascotArt(mascot, false, false, Modifier.fillMaxSize().padding(3.dp))
            if (favorite) Box(Modifier.align(Alignment.TopEnd).padding(7.dp)) { Symbol(Glyph.Heart, Accent, 15, filled = true) }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(mascot.name, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (active) Symbol(Glyph.Check, Accent, 14)
        }
    }
}

@Composable
private fun BottomTabs(current: Page, select: (Page) -> Unit) {
    HorizontalDivider(color = Line)
    Row(Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Page.entries.forEach { page ->
            Row(Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                .background(if (page == current) RosePaper else Paper)
                .selectable(page == current, role = Role.Tab) { select(page) }
                .heightIn(min = 48.dp).padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Symbol(page.icon, if (page == current) Accent else Muted, 18)
                Spacer(Modifier.width(8.dp))
                Text(page.label, color = if (page == current) Accent else Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MascotDialog(
    mascot: Mascot, canSelectInApp: Boolean, saved: Boolean, initialPower: Boolean, motion: Boolean,
    close: () -> Unit, favorite: () -> Unit, apply: () -> Unit, useInApp: () -> Unit
) {
    var mode by rememberSaveable(mascot.id) { mutableStateOf(if (initialPower) Mode.Power else Mode.Idle) }
    Dialog(onDismissRequest = close) {
        Surface(color = Paper, shape = RoundedCornerShape(25.dp)) {
            Column(Modifier.widthIn(max = 460.dp).verticalScroll(rememberScrollState()).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(mascot.family.label, Modifier.weight(1f).padding(start = 8.dp), color = Accent, fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold)
                    IconButton(favorite, Modifier.semantics { contentDescription = if (saved) "Remove from favorites" else "Add to favorites" }) {
                        Symbol(Glyph.Heart, Accent, 22, saved)
                    }
                    IconButton(close, Modifier.semantics { contentDescription = "Close companion" }) { Symbol(Glyph.Close, Ink, 20) }
                }
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(mascot.paper), contentAlignment = Alignment.Center) {
                    MascotArt(mascot, when (mode) {
                        Mode.Live -> initialPower
                        Mode.Power -> true
                        Mode.Idle -> false
                    }, motion, Modifier.size(180.dp), scenic = true)
                }
                Spacer(Modifier.height(8.dp))
                EditorialTitle(mascot.name)
                Text(mascot.blurb, color = Muted, fontSize = 13.sp, fontStyle = FontStyle.Italic)
                Spacer(Modifier.height(12.dp))
                Modes(mode) { mode = it }
                Spacer(Modifier.height(10.dp))
                Button(onClick = apply, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                    Text("Apply to screen")
                }
                if (canSelectInApp) {
                    TextButton(onClick = useInApp, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Use in app only")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    motion: Boolean, overlayVisible: Boolean, change: (Boolean) -> Unit, toggleOverlay: () -> Unit,
    privacy: () -> Unit, support: () -> Unit, compact: Boolean, changeCompact: (Boolean) -> Unit,
    rightGap: Int, changeGap: (Int) -> Unit, close: () -> Unit
) {
    Dialog(onDismissRequest = close) {
        Surface(color = Paper, shape = RoundedCornerShape(25.dp)) {
            Column(Modifier.widthIn(max = 410.dp).verticalScroll(rememberScrollState()).padding(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { EditorialTitle("Settings") }
                    IconButton(close, Modifier.semantics { contentDescription = "Close settings" }) { Symbol(Glyph.Close, Ink, 20) }
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 55.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Play animations", color = Ink, fontWeight = FontWeight.SemiBold)
                        Text("Turn off movement for still portraits.", color = Muted, fontSize = 12.sp)
                    }
                    Switch(motion, change, Modifier.semantics { contentDescription = "Play animations" })
                }
                HorizontalDivider(color = Line)
                IndicatorControl(overlayVisible, toggleOverlay)
                if (BatteryAccessibilityService.supportsBadge) {
                    HorizontalDivider(color = Line)
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Top badge", color = Ink, fontWeight = FontWeight.SemiBold)
                            val hint = when {
                                !compact -> "The full strip sits below the status bar."
                                overlayVisible && BatteryAccessibilityService.belowBar.value ->
                                    "The badge sits below the top right corner to avoid a crowded row."
                                else -> "Show your companion at the top right. Android keeps its own battery icon."
                            }
                            Text(hint, color = Muted, fontSize = 12.sp)
                        }
                        Switch(compact, changeCompact, Modifier.semantics { contentDescription = "Top badge" })
                    }
                    if (compact) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Right spacing", Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                            TextButton({ changeGap(DefaultRightGapDp) }) { Text("Reset") }
                        }
                        Text("Reduce spacing to move closer to the right edge. Leave room for system icons.",
                            color = Muted, fontSize = 12.sp)
                        Slider(
                            value = rightGap.toFloat(),
                            onValueChange = { changeGap(it.roundToInt()) },
                            modifier = Modifier.semantics { contentDescription = "Right spacing" },
                            valueRange = 0f..MaxRightGapDp.toFloat(),
                            steps = MaxRightGapDp / 4 - 1
                        )
                    }
                }
                listOf("Privacy policy" to privacy, "Email support" to support).forEach { (label, action) ->
                    HorizontalDivider(color = Line)
                    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = action).heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), color = Ink)
                        Symbol(Glyph.Arrow, Accent, 18)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, color = Ink, fontSize = 32.sp, lineHeight = 36.sp,
        fontFamily = FontFamily.Serif, letterSpacing = (-1.05).sp)
}

@Composable
private fun Capsule(label: String, icon: Glyph) {
    Row(Modifier.clip(CircleShape).background(Paper.copy(alpha = .87f)).padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Symbol(icon, Accent, 14)
        Spacer(Modifier.width(5.dp))
        Text(label, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Symbol(icon: Glyph, tint: Color, dp: Int, filled: Boolean = false) {
    val vector = remember(icon) {
        when (icon) {
            Glyph.Heart -> heart(12f, 12f, 8.5f)
            Glyph.Battery -> path("M4 7 H18 Q20 7 20 9 V15 Q20 17 18 17 H4 Q2 17 2 15 V9 Q2 7 4 7Z M22 10 V14 M6 12 H12")
            Glyph.Grid -> path("M4 4 H10 V10 H4Z M14 4 H20 V10 H14Z M4 14 H10 V20 H4Z M14 14 H20 V20 H14Z")
            Glyph.Gear -> path("M10 3 H14 L15 6 L18 6 L20 9 L18 12 L20 15 L18 18 L15 18 L14 21 H10 L9 18 H6 L4 15 L6 12 L4 9 L6 6 H9Z M15 12 A3 3 0 1 1 9 12 A3 3 0 1 1 15 12Z")
            Glyph.Bolt -> path("M13 2 L5 14 H11 L10 22 L19 10 H13Z")
            Glyph.Moon -> path("M20 15 A9 9 0 0 1 9 4 A8.6 8.6 0 1 0 20 15Z")
            Glyph.Activity -> path("M2 12 H6 L9 6 L13 18 L16 12 H22")
            Glyph.Close -> path("M6 6 L18 18 M18 6 L6 18")
            Glyph.Arrow -> path("M6 17 L18 5 M8 5 H18 V15")
            Glyph.Check -> path("M4 12 L9 17 L20 6")
        }
    }
    Canvas(Modifier.size(dp.dp)) {
        scale(size.width / 24f, size.height / 24f, Offset.Zero) {
            if (filled) drawPath(vector, tint)
            else drawPath(vector, tint, style = Stroke(1.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
