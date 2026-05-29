package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Alarm
import com.example.ui.theme.*
import com.example.ui.viewmodel.ClockTab
import com.example.ui.viewmodel.ClockViewModel
import com.example.ui.viewmodel.CityClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.graphicsLayer
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockAppScreen(
    viewModel: ClockViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val triggeredAlarm by viewModel.triggeredAlarm.collectAsStateWithLifecycle()

    // Run demographic check on launch
    LaunchedEffect(Unit) {
        viewModel.startTicker()
        viewModel.checkAndPopulateDefaultAlarms()
    }

    // Triggered Alarm UI Dialog overlay (if any matches)
    if (triggeredAlarm != null) {
        AlarmTriggeredDialog(
            alarm = triggeredAlarm!!,
            onDismiss = { viewModel.dismissTriggeredAlarm() },
            onSnooze = { viewModel.snoozeTriggeredAlarm() }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            ClockBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        containerColor = SpaceBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith
                    fadeOut(animationSpec = tween(220))
                },
                label = "TabContentTransition"
            ) { tab ->
                when (tab) {
                    ClockTab.CLOCK -> WorldClockTabContent(viewModel)
                    ClockTab.ALARM -> AlarmTabContent(viewModel)
                    ClockTab.STOPWATCH -> StopwatchTabContent(viewModel)
                    ClockTab.TIMER -> TimerTabContent(viewModel)
                }
            }
        }
    }
}

// Bottom navigation bar aligned to cyberpunk neon palette
@Composable
fun ClockBottomNavigation(
    selectedTab: ClockTab,
    onTabSelected: (ClockTab) -> Unit
) {
    NavigationBar(
        containerColor = DarkSurface,
        tonalElevation = 2.dp,
        modifier = Modifier.testTag("bottom_nav_bar")
    ) {
        NavigationBarItem(
            selected = selectedTab == ClockTab.CLOCK,
            onClick = { onTabSelected(ClockTab.CLOCK) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ClockTab.CLOCK) Icons.Filled.Public else Icons.Outlined.Public,
                    contentDescription = "World Clock Tab"
                )
            },
            label = { Text("World Clock") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceBlack,
                selectedTextColor = NeonCyan,
                indicatorColor = NeonCyan,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            ),
            modifier = Modifier.testTag("nav_item_clock")
        )

        NavigationBarItem(
            selected = selectedTab == ClockTab.ALARM,
            onClick = { onTabSelected(ClockTab.ALARM) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ClockTab.ALARM) Icons.Filled.Alarm else Icons.Outlined.Alarm,
                    contentDescription = "Alarms Tab"
                )
            },
            label = { Text("Alarms") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceBlack,
                selectedTextColor = NeonEmerald,
                indicatorColor = NeonEmerald,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            ),
            modifier = Modifier.testTag("nav_item_alarm")
        )

        NavigationBarItem(
            selected = selectedTab == ClockTab.STOPWATCH,
            onClick = { onTabSelected(ClockTab.STOPWATCH) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ClockTab.STOPWATCH) Icons.Filled.Timer else Icons.Outlined.Timer,
                    contentDescription = "Stopwatch Tab"
                )
            },
            label = { Text("Stopwatch") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceBlack,
                selectedTextColor = neonColorForTab(ClockTab.STOPWATCH),
                indicatorColor = neonColorForTab(ClockTab.STOPWATCH),
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            ),
            modifier = Modifier.testTag("nav_item_stopwatch")
        )

        NavigationBarItem(
            selected = selectedTab == ClockTab.TIMER,
            onClick = { onTabSelected(ClockTab.TIMER) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == ClockTab.TIMER) Icons.Filled.HourglassFull else Icons.Outlined.HourglassEmpty,
                    contentDescription = "Timer Tab"
                )
            },
            label = { Text("Timer") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceBlack,
                selectedTextColor = NeonCoral,
                indicatorColor = NeonCoral,
                unselectedIconColor = MutedText,
                unselectedTextColor = MutedText
            ),
            modifier = Modifier.testTag("nav_item_timer")
        )
    }
}

fun neonColorForTab(tab: ClockTab): Color {
    return when (tab) {
        ClockTab.CLOCK -> NeonCyan
        ClockTab.ALARM -> NeonEmerald
        ClockTab.STOPWATCH -> HotPink
        ClockTab.TIMER -> NeonCoral
    }
}

// --- 1. WORLD CLOCK TAB IMPLEMENTATION ---
@Composable
fun WorldClockTabContent(viewModel: ClockViewModel) {
    val currentTime by viewModel.currentTime.collectAsStateWithLifecycle()
    val selectedCities by viewModel.selectedCities.collectAsStateWithLifecycle()
    var showCitySelector by remember { mutableStateOf(false) }

    if (showCitySelector) {
        CitySelectionDialog(
            cities = viewModel.availableCities,
            selectedNames = selectedCities,
            onToggle = { viewModel.toggleCitySelection(it) },
            onDismiss = { showCitySelector = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App title header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "World Clock",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BrightWhite
                )
                Text(
                    text = "Local: " + currentTime.zone.id,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }

            IconButton(
                onClick = { showCitySelector = true },
                modifier = Modifier
                    .background(DarkCard, CircleShape)
                    .testTag("add_city_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Select Cities",
                    tint = NeonCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual Analog Clock Face
        Box(
            modifier = Modifier
                .size(230.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(DarkCard, SpaceBlack)
                    ),
                    shape = CircleShape
                )
                .border(1.5.dp, NeonCyan.copy(alpha = 0.5f), CircleShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            AnalogClockCanvas(time = currentTime)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Digital Display of current local time
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            val systemTimeFormatted = currentTime.format(DateTimeFormatter.ofPattern("hh:mm:ss a"))
            val systemDateFormatted = currentTime.format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"))

            Text(
                text = systemTimeFormatted,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = NeonCyan,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = systemDateFormatted,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MutedText,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // World Cities List
        Text(
            text = "Tracked Cities",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MutedText,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val trackedCities = viewModel.availableCities.filter { selectedCities.contains(it.name) }
            items(trackedCities) { city ->
                val cityTime = currentTime.withZoneSameInstant(city.zoneId)
                WorldCityRow(cityName = city.name, time = cityTime) {
                    viewModel.toggleCitySelection(city.name)
                }
            }
        }
    }
}

@Composable
fun AnalogClockCanvas(time: ZonedDateTime, modifier: Modifier = Modifier) {
    val neonCyan = NeonCyan
    val muted = MutedText

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        // Draw 12 hour ticks
        for (i in 0 until 12) {
            val angle = i * 30 * Math.PI / 180
            val isMajor = i % 3 == 0
            val tickLength = if (isMajor) 14.dp.toPx() else 8.dp.toPx()
            val strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
            val color = if (isMajor) neonCyan else muted.copy(alpha = 0.5f)

            val startX = (center.x + (radius - tickLength - 4.dp.toPx()) * sin(angle)).toFloat()
            val startY = (center.y - (radius - tickLength - 4.dp.toPx()) * cos(angle)).toFloat()
            val endX = (center.x + (radius - 4.dp.toPx()) * sin(angle)).toFloat()
            val endY = (center.y - (radius - 4.dp.toPx()) * cos(angle)).toFloat()

            drawLine(
                color = color,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        // Hand configurations
        val sec = time.second + (time.nano / 1_000_000_000f) // smooth sweep seconds
        val min = time.minute + sec / 60f
        val hr = (time.hour % 12) + min / 60f

        // Hour hand (Short, stout)
        val hrAngle = hr * 30 * Math.PI / 180
        val hrLength = radius * 0.5f
        val hrEnd = Offset(
            (center.x + hrLength * sin(hrAngle)).toFloat(),
            (center.y - hrLength * cos(hrAngle)).toFloat()
        )
        drawLine(
            color = BrightWhite,
            start = center,
            end = hrEnd,
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Minute hand (Medium length)
        val minAngle = min * 6 * Math.PI / 180
        val minLength = radius * 0.75f
        val minEnd = Offset(
            (center.x + minLength * sin(minAngle)).toFloat(),
            (center.y - minLength * cos(minAngle)).toFloat()
        )
        drawLine(
            color = BrightWhite.copy(alpha = 0.8f),
            start = center,
            end = minEnd,
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Sweep Second hand (Thin, cyan neon)
        val secAngle = sec * 6 * Math.PI / 180
        val secLength = radius * 0.85f
        val secEnd = Offset(
            (center.x + secLength * sin(secAngle)).toFloat(),
            (center.y - secLength * cos(secAngle)).toFloat()
        )
        drawLine(
            color = neonCyan,
            start = center,
            end = secEnd,
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Draw Center Pin Node
        drawCircle(
            color = neonCyan,
            radius = 6.dp.toPx(),
            center = center
        )
        drawCircle(
            color = SpaceBlack,
            radius = 2.5.dp.toPx(),
            center = center
        )
    }
}

@Composable
fun WorldCityRow(
    cityName: String,
    time: ZonedDateTime,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrightWhite
                )
                // Offset calculation text
                val offset = time.offset.id
                val amPm = time.format(DateTimeFormatter.ofPattern("a"))
                Text(
                    text = "Offset $offset • $amPm",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = time.format(DateTimeFormatter.ofPattern("hh:mm")),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    color = NeonCyan,
                    modifier = Modifier.padding(end = 12.dp)
                )

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove city",
                        tint = NeonCoral.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CitySelectionDialog(
    cities: List<CityClock>,
    selectedNames: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure World Time") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
            ) {
                items(cities) { city ->
                    val isChecked = selectedNames.contains(city.name)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggle(city.name) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { onToggle(city.name) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NeonCyan,
                                uncheckedColor = MutedText
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = city.name,
                            color = BrightWhite,
                            fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = NeonCyan)
            }
        },
        containerColor = DarkSurface,
        titleContentColor = BrightWhite
    )
}

// --- 2. ALARM TAB IMPLEMENTATION ---
@Composable
fun AlarmTabContent(viewModel: ClockViewModel) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var alarmToEdit by remember { mutableStateOf<Alarm?>(null) }

    if (showAddDialog) {
        AlarmEditDialog(
            alarm = null,
            onDismiss = { showAddDialog = false },
            onSave = { h, m, label, repeat, sound, vib ->
                viewModel.addAlarm(h, m, label, repeat, sound, vib)
                showAddDialog = false
            }
        )
    }

    if (alarmToEdit != null) {
        AlarmEditDialog(
            alarm = alarmToEdit,
            onDismiss = { alarmToEdit = null },
            onSave = { h, m, label, repeat, sound, vib ->
                viewModel.updateAlarm(alarmToEdit!!.copy(
                    hour = h,
                    minute = m,
                    label = label,
                    repeatDays = repeat,
                    soundName = sound,
                    vibrate = vib
                ))
                alarmToEdit = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Alarms",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BrightWhite
                    )
                    Text(
                        text = "Set customizable recurring alerts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }

                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .background(DarkCard, CircleShape)
                        .testTag("add_alarm_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Alarm",
                        tint = NeonEmerald
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (alarms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AlarmOff,
                            contentDescription = "No Alarms",
                            tint = MutedText,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Alarms set",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightWhite
                        )
                        Text(
                            text = "Tap the + button to build an alarm",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(alarms) { alarm ->
                        AlarmRowCard(
                            alarm = alarm,
                            onToggle = { viewModel.toggleAlarm(alarm) },
                            onDelete = { viewModel.deleteAlarm(alarm) },
                            onClick = { alarmToEdit = alarm }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlarmRowCard(
    alarm: Alarm,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("alarm_card_${alarm.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (alarm.isEnabled) DarkSurface else DarkSurface.copy(alpha = 0.5f)
        ),
        border = BorderStroke(
            1.dp,
            if (alarm.isEnabled) NeonEmerald.copy(alpha = 0.3f) else Color.Transparent
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Alarm standard label / tag
                if (alarm.label.isNotEmpty()) {
                    Text(
                        text = alarm.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (alarm.isEnabled) NeonEmerald else MutedText
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Big Hour/Minute digital display
                Text(
                    text = alarm.formatTime(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = if (alarm.isEnabled) BrightWhite else MutedText
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Repeat highlights
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val daysOfWeekLetters = listOf("S", "M", "T", "W", "T", "F", "S")
                    val repeatFlags = alarm.repeatDaysList

                    if (repeatFlags.isEmpty()) {
                        Text(
                            text = "Once",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                    } else {
                        daysOfWeekLetters.forEachIndexed { index, letter ->
                            val isRepeatDay = repeatFlags.contains(index + 1)
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        color = if (isRepeatDay && alarm.isEnabled) NeonEmerald else if (isRepeatDay) GraphiteGray else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = 0.5.dp,
                                        color = if (isRepeatDay) Color.Transparent else MutedText.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRepeatDay && alarm.isEnabled) SpaceBlack else if (isRepeatDay) BrightWhite else MutedText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (alarm.vibrate) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = "Vibration enabled",
                            tint = MutedText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SpaceBlack,
                        checkedTrackColor = NeonEmerald,
                        uncheckedThumbColor = MutedText,
                        uncheckedTrackColor = DarkCard
                    ),
                    modifier = Modifier.testTag("alarm_switcher_${alarm.id}")
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete alarm",
                        tint = NeonCoral.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Elegant modal dialog to set alarm details
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditDialog(
    alarm: Alarm?,
    onDismiss: () -> Unit,
    onSave: (hour: Int, minute: Int, label: String, repeatDays: String, sound: String, vibrate: Boolean) -> Unit
) {
    var selectedHour by remember { mutableStateOf(alarm?.hour ?: 7) }
    var selectedMinute by remember { mutableStateOf(alarm?.minute ?: 0) }
    var amPmState by remember { mutableStateOf(if (selectedHour >= 12) "PM" else "AM") }
    var labelInput by remember { mutableStateOf(alarm?.label ?: "") }
    var selectedSound by remember { mutableStateOf(alarm?.soundName ?: "Classic Ring") }
    var vibrateInput by remember { mutableStateOf(alarm?.vibrate ?: true) }

    val initialDays = alarm?.repeatDaysList ?: emptyList()
    val repeatDaysSet = remember { mutableStateMapOf<Int, Boolean>().apply {
        (1..7).forEach { day -> this[day] = initialDays.contains(day) }
    } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (alarm == null) "Schedule Alarm" else "Configure Alarm",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BrightWhite
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Time Selector Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Custom Hour Selector Spinner row
                    Row(
                        modifier = Modifier
                            .background(DarkCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            var currentHour = selectedHour
                            currentHour = if (currentHour == 0) 23 else currentHour - 1
                            selectedHour = currentHour
                            amPmState = if (currentHour >= 12) "PM" else "AM"
                        }) {
                            Icon(Icons.Default.KeyboardArrowDown, "Minus Hour", tint = NeonEmerald)
                        }

                        val h12 = when {
                            selectedHour == 0 -> 12
                            selectedHour > 12 -> selectedHour - 12
                            else -> selectedHour
                        }
                        Text(
                            text = String.format("%02d", h12),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = BrightWhite,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        IconButton(onClick = {
                            var currentHour = selectedHour
                            currentHour = if (currentHour == 23) 0 else currentHour + 1
                            selectedHour = currentHour
                            amPmState = if (currentHour >= 12) "PM" else "AM"
                        }) {
                            Icon(Icons.Default.KeyboardArrowUp, "Plus Hour", tint = NeonEmerald)
                        }
                    }

                    Text(
                        text = ":",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedText,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Minute Row
                    Row(
                        modifier = Modifier
                            .background(DarkCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            selectedMinute = if (selectedMinute == 0) 59 else selectedMinute - 1
                        }) {
                            Icon(Icons.Default.KeyboardArrowDown, "Minus Minute", tint = NeonEmerald)
                        }

                        Text(
                            text = String.format("%02d", selectedMinute),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = BrightWhite,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        IconButton(onClick = {
                            selectedMinute = if (selectedMinute == 59) 0 else selectedMinute + 1
                        }) {
                            Icon(Icons.Default.KeyboardArrowUp, "Plus Minute", tint = NeonEmerald)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // AM / PM Switch Block
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkCard)
                            .clickable {
                                // Toggle hours by 12 to shift AM/PM
                                if (amPmState == "AM") {
                                    selectedHour = (selectedHour + 12) % 24
                                    amPmState = "PM"
                                } else {
                                    selectedHour = (selectedHour - 12 + 24) % 24
                                    amPmState = "AM"
                                }
                            }
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = amPmState,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonEmerald
                        )
                    }
                }

                // Label Entry
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { labelInput = it },
                    label = { Text("Alarm Note") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonEmerald,
                        unfocusedBorderColor = MutedText.copy(alpha = 0.3f),
                        focusedLabelColor = NeonEmerald,
                        unfocusedLabelColor = MutedText,
                        focusedTextColor = BrightWhite,
                        unfocusedTextColor = BrightWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("alarm_input_label"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                // Repeat highlight days selection
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Days Repeat",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")
                        (1..7).forEach { dayIndex ->
                            val isSelected = repeatDaysSet[dayIndex] ?: false
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(
                                        color = if (isSelected) NeonEmerald else DarkCard,
                                        shape = CircleShape
                                    )
                                    .clickable { repeatDaysSet[dayIndex] = !isSelected }
                                    .border(
                                        1.dp,
                                        if (isSelected) Color.Transparent else MutedText.copy(alpha = 0.2f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNames[dayIndex - 1],
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) SpaceBlack else BrightWhite
                                )
                            }
                        }
                    }
                }

                // Vibration Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Vibration, "Vibe Config", tint = MutedText)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vibration Alert", color = BrightWhite, fontSize = 14.sp)
                    }
                    Switch(
                        checked = vibrateInput,
                        onCheckedChange = { vibrateInput = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SpaceBlack,
                            checkedTrackColor = NeonEmerald,
                            uncheckedTrackColor = DarkCard
                        )
                    )
                }

                // Sound Selector Spinner row emulation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkCard)
                        .clickable {
                            val listSounds = listOf("Classic Ring", "Digital Beeps", "Soft Radiant", "Rooster")
                            val nextIndex = (listSounds.indexOf(selectedSound) + 1) % listSounds.size
                            selectedSound = listSounds[nextIndex]
                        }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, "Sound Icon", tint = MutedText)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Ringtone", color = BrightWhite, fontSize = 14.sp)
                    }
                    Text(
                        text = selectedSound,
                        color = NeonEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val repeatStr = repeatDaysSet.entries
                        .filter { it.value }
                        .map { it.key }
                        .joinToString(",")
                    onSave(selectedHour, selectedMinute, labelInput, repeatStr, selectedSound, vibrateInput)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                modifier = Modifier.testTag("alarm_save_button")
            ) {
                Text("Save", color = SpaceBlack, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("alarm_cancel_button")
            ) {
                Text("Cancel", color = MutedText)
            }
        },
        containerColor = DarkSurface,
        titleContentColor = BrightWhite
    )
}

@Composable
fun AlarmTriggeredDialog(
    alarm: Alarm,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.AccessAlarm,
                    contentDescription = "Triggered Alert",
                    tint = NeonCoral,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Alarm Ringing!",
                    color = BrightWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = alarm.formatTime(),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = NeonCoral
                )
                if (alarm.label.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = alarm.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = BrightWhite
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Playing Sound: " + alarm.soundName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                modifier = Modifier.fillMaxWidth(0.5f).testTag("alarm_dismiss_action")
            ) {
                Text("Stop", color = SpaceBlack, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onSnooze,
                border = BorderStroke(1.dp, NeonCoral),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCoral),
                modifier = Modifier.fillMaxWidth(0.5f).padding(end = 8.dp).testTag("alarm_snooze_action")
            ) {
                Text("Snooze (+5m)", fontWeight = FontWeight.Bold)
            }
        },
        containerColor = DarkSurface
    )
}

// --- 3. STOPWATCH TAB IMPLEMENTATION ---
@Composable
fun StopwatchTabContent(viewModel: ClockViewModel) {
    val duration by viewModel.stopwatchTime.collectAsStateWithLifecycle()
    val isRunning by viewModel.stopwatchRunning.collectAsStateWithLifecycle()
    val laps by viewModel.lapTimes.collectAsStateWithLifecycle()

    // Parse milliseconds into MM:SS.hh formatted digital read
    val hundredths = (duration % 1000) / 10
    val totalSeconds = duration / 1000
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600

    val stopwatchText = if (hours > 0) {
        String.format("%02d:%02d:%02d.%02d", hours, minutes, seconds, hundredths)
    } else {
        String.format("%02d:%02d.%02d", minutes, seconds, hundredths)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Stopwatch",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BrightWhite
            )
            Text(
                text = "Accurate millisecond feedback loops",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Center Pulsing chronometer disc
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(DarkCard, SpaceBlack)
                    ),
                    shape = CircleShape
                )
                .border(2.dp, HotPink.copy(alpha = if (isRunning) 0.8f else 0.3f), CircleShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            StopwatchPulseCircle(isRunning = isRunning)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = HotPink.copy(alpha = 0.6f),
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stopwatchText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = BrightWhite,
                    letterSpacing = (-1).sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isRunning) "Running" else if (duration > 0) "Paused" else "Idle",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isRunning) NeonEmerald else MutedText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Muted Lap or Reset Button
            IconButton(
                onClick = {
                    if (isRunning) {
                        viewModel.recordLap()
                    } else {
                        viewModel.resetStopwatch()
                    }
                },
                enabled = duration > 0L,
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = if (duration > 0L) DarkCard else DarkCard.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .testTag("stopwatch_lap_reset_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Flag else Icons.Default.Refresh,
                    contentDescription = if (isRunning) "Lap" else "Reset",
                    tint = if (duration > 0L) BrightWhite else MutedText
                )
            }

            // Big Glowing Play / Pause
            FloatingActionButton(
                onClick = {
                    if (isRunning) {
                        viewModel.pauseStopwatch()
                    } else {
                        viewModel.startStopwatch()
                    }
                },
                containerColor = if (isRunning) NeonCoral else NeonCyan,
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("stopwatch_toggle_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Start",
                    tint = SpaceBlack,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Laps Record Row List
        if (laps.isNotEmpty()) {
            Text(
                text = "Recorded Laps",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MutedText,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 6.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(laps.size) { index ->
                    val lapTime = laps[index]
                    val lapIdx = laps.size - index

                    // Calculate difference from previous lap
                    val prevLap = if (index + 1 < laps.size) laps[index + 1] else 0L
                    val diff = lapTime - prevLap
                    val diffHundredths = (diff % 1000) / 10
                    val diffSec = (diff / 1000) % 60
                    val diffMin = (diff / 60000) % 60
                    val diffStr = String.format("+%02d:%02d.%02d", diffMin, diffSec, diffHundredths)

                    LapRowCard(lapNumber = lapIdx, absoluteTime = lapTime, difference = diffStr)
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun StopwatchPulseCircle(isRunning: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "PulseEffect")
    val scaleFactor by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    val currentScale = if (isRunning) scaleFactor else 1.0f

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .scale(currentScale)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        if (isRunning) {
            drawCircle(
                color = HotPink.copy(alpha = 0.08f),
                radius = radius,
                center = center
            )
        }
    }
}

fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.graphicsLayer(
        scaleX = scale,
        scaleY = scale
    )
)

@Composable
fun LapRowCard(lapNumber: Int, absoluteTime: Long, difference: String) {
    val hundredths = (absoluteTime % 1000) / 10
    val seconds = (absoluteTime / 1000) % 60
    val minutes = (absoluteTime / 60000) % 60

    val lapText = String.format("%02d:%02d.%02d", minutes, seconds, hundredths)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(DarkCard, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$lapNumber",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HotPink
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = lapText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    color = BrightWhite
                )
            }

            Text(
                text = difference,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MutedText
            )
        }
    }
}

// --- 4. COUNTERTIMER TAB IMPLEMENTATION ---
@Composable
fun TimerTabContent(viewModel: ClockViewModel) {
    val totalSeconds by viewModel.timerTotalDuration.collectAsStateWithLifecycle()
    val remainingSeconds by viewModel.timerRemainingTime.collectAsStateWithLifecycle()
    val isRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
    val isCompleted by viewModel.timerCompleted.collectAsStateWithLifecycle()

    var showCustomPicker by remember { mutableStateOf(false) }

    // Alarm completion dialog (to dismiss the beep)
    if (isCompleted) {
        AlertDialog(
            onDismissRequest = { viewModel.clearTimerOnCompletion() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HourglassDisabled, "Timer alert", tint = NeonCoral)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Timer Complete!")
                }
            },
            text = { Text("Your countdown duration has expired successfully.", color = BrightWhite) },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearTimerOnCompletion() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCoral)
                ) {
                    Text("Stop", color = SpaceBlack, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DarkSurface
        )
    }

    if (showCustomPicker) {
        CustomTimerDurationDialog(
            currentSeconds = totalSeconds,
            onDismiss = { showCustomPicker = false },
            onDone = { seconds ->
                viewModel.setTimerDuration(seconds)
                showCustomPicker = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Timer",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BrightWhite
            )
            Text(
                text = "Dynamic circular countdown triggers",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large Arc Countdown Circle Gauge
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(
                    brush = Brush.radialGradient(colors = listOf(DarkCard, SpaceBlack)),
                    shape = CircleShape
                )
                .clickable {
                    if (!isRunning) showCustomPicker = true
                }
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            val progressFraction = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f

            TimerAnimatedRing(progress = progressFraction)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Hourglasses representation
                Icon(
                    imageVector = Icons.Default.HourglassEmpty,
                    contentDescription = null,
                    tint = NeonCoral.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Time Remaining Formatter
                val formatRemHour = remainingSeconds / 3600
                val formatRemMin = (remainingSeconds / 60) % 60
                val formatRemSec = remainingSeconds % 60

                val timerText = if (formatRemHour > 0) {
                    String.format("%02d:%02d:%02d", formatRemHour, formatRemMin, formatRemSec)
                } else {
                    String.format("%02d:%02d", formatRemMin, formatRemSec)
                }

                Text(
                    text = timerText,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = BrightWhite
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Tap to edit",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isRunning) MutedText.copy(alpha = 0.5f) else NeonCoral,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Preset Shortcut Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf(
                "1 Min" to 60L,
                "5 Mins" to 300L,
                "10 Mins" to 600L,
                "30 Mins" to 1800L
            )
            presets.forEach { (label, secs) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (totalSeconds == secs) NeonCoral.copy(alpha = 0.15f) else DarkCard)
                        .border(
                            1.dp,
                            if (totalSeconds == secs) NeonCoral else GraphiteGray,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = !isRunning) {
                            viewModel.setTimerDuration(secs)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (totalSeconds == secs) NeonCoral else BrightWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Timer Controls play layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset Button
            IconButton(
                onClick = { viewModel.resetTimer() },
                modifier = Modifier
                    .size(56.dp)
                    .background(DarkCard, CircleShape)
                    .testTag("timer_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Timer",
                    tint = BrightWhite
                )
            }

            // Play/Pause Glowing Button
            FloatingActionButton(
                onClick = {
                    if (isRunning) {
                        viewModel.pauseTimer()
                    } else {
                        viewModel.startTimer()
                    }
                },
                containerColor = if (isRunning) NeonCoral else NeonCyan,
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("timer_toggle_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Start",
                    tint = SpaceBlack,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
fun TimerAnimatedRing(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val sizeMin = size.minDimension
        val strokeWidth = 8.dp.toPx()
        val radius = (sizeMin - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        // Draw muted track trail background
        drawCircle(
            color = GraphiteGray.copy(alpha = 0.4f),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        // Draw glowing countdown progress arc sweep
        drawArc(
            color = NeonCoral,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

// Selector overlay to customize custom timer parameters
@Composable
fun CustomTimerDurationDialog(
    currentSeconds: Long,
    onDismiss: () -> Unit,
    onDone: (Long) -> Unit
) {
    var minInput by remember { mutableStateOf((currentSeconds / 60 % 60).toInt()) }
    var secInput by remember { mutableStateOf((currentSeconds % 60).toInt()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Timer Grid", color = BrightWhite) },
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Min selector spinner
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Minutes", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    Row(
                        modifier = Modifier
                            .background(DarkCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (minInput > 0) minInput-- }) {
                            Icon(Icons.Default.KeyboardArrowDown, "Minus Minute", tint = NeonCoral)
                        }
                        Text(
                            text = String.format("%02d", minInput),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = BrightWhite
                        )
                        IconButton(onClick = { if (minInput < 59) minInput++ }) {
                            Icon(Icons.Default.KeyboardArrowUp, "Plus Minute", tint = NeonCoral)
                        }
                    }
                }

                Text(":", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MutedText)

                // Sec selector spinner
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Seconds", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    Row(
                        modifier = Modifier
                            .background(DarkCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (secInput > 0) secInput-- }) {
                            Icon(Icons.Default.KeyboardArrowDown, "Minus Second", tint = NeonCoral)
                        }
                        Text(
                            text = String.format("%02d", secInput),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = BrightWhite
                        )
                        IconButton(onClick = { if (secInput < 59) secInput++ }) {
                            Icon(Icons.Default.KeyboardArrowUp, "Plus Second", tint = NeonCoral)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalSecs = (minInput * 60) + secInput
                    onDone(finalSecs.toLong().coerceAtLeast(1L))
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCoral)
            ) {
                Text("Confirm", color = SpaceBlack, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = MutedText)
            }
        },
        containerColor = DarkSurface
    )
}
