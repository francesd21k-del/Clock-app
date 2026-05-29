package com.example.ui.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AlarmDatabase
import com.example.data.model.Alarm
import com.example.data.repository.AlarmRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

enum class ClockTab {
    CLOCK, ALARM, STOPWATCH, TIMER
}

data class CityClock(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val zoneId: ZoneId,
    val isDefault: Boolean = false
)

class ClockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AlarmRepository

    init {
        val database = AlarmDatabase.getDatabase(application)
        repository = AlarmRepository(database.alarmDao())
    }

    // Tab state
    private val _selectedTab = MutableStateFlow(ClockTab.CLOCK)
    val selectedTab: StateFlow<ClockTab> = _selectedTab.asStateFlow()

    fun selectTab(tab: ClockTab) {
        _selectedTab.value = tab
    }

    // Time ticks for Clock (ZonedDateTime of system timezone)
    private val _currentTime = MutableStateFlow(ZonedDateTime.now())
    val currentTime: StateFlow<ZonedDateTime> = _currentTime.asStateFlow()

    // World Clock cities
    val availableCities = listOf(
        CityClock(name = "London", zoneId = ZoneId.of("Europe/London"), isDefault = true),
        CityClock(name = "New York", zoneId = ZoneId.of("America/New_York"), isDefault = true),
        CityClock(name = "Tokyo", zoneId = ZoneId.of("Asia/Tokyo"), isDefault = true),
        CityClock(name = "Sydney", zoneId = ZoneId.of("Australia/Sydney")),
        CityClock(name = "Paris", zoneId = ZoneId.of("Europe/Paris")),
        CityClock(name = "Cairo", zoneId = ZoneId.of("Africa/Cairo")),
        CityClock(name = "New Delhi", zoneId = ZoneId.of("Asia/Kolkata")),
        CityClock(name = "Singapore", zoneId = ZoneId.of("Asia/Singapore")),
        CityClock(name = "Los Angeles", zoneId = ZoneId.of("America/Los_Angeles")),
        CityClock(name = "São Paulo", zoneId = ZoneId.of("America/Sao_Paulo"))
    )

    private val _selectedCities = MutableStateFlow<Set<String>>(
        availableCities.filter { it.isDefault }.map { it.name }.toSet()
    )
    val selectedCities: StateFlow<Set<String>> = _selectedCities.asStateFlow()

    fun toggleCitySelection(cityName: String) {
        val currentSet = _selectedCities.value.toMutableSet()
        if (currentSet.contains(cityName)) {
            // Put a floor of at least 1 city to display
            if (currentSet.size > 1) {
                currentSet.remove(cityName)
            }
        } else {
            currentSet.add(cityName)
        }
        _selectedCities.value = currentSet
    }

    // Room Alarms Flow
    val alarms: StateFlow<List<Alarm>> = repository.allAlarms
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Triggered alarm (when time matches)
    private val _triggeredAlarm = MutableStateFlow<Alarm?>(null)
    val triggeredAlarm: StateFlow<Alarm?> = _triggeredAlarm.asStateFlow()

    private var alarmDismissedThisMinute = false
    private var lastCheckedMinute = -1

    // Add default values if list is empty
    fun checkAndPopulateDefaultAlarms() {
        viewModelScope.launch {
            if (alarms.value.isEmpty()) {
                repository.insert(Alarm(hour = 7, minute = 0, label = "Morning Wake Up", isEnabled = true))
                repository.insert(Alarm(hour = 8, minute = 30, label = "Work Briefing", isEnabled = false))
            }
        }
    }

    fun addAlarm(hour: Int, minute: Int, label: String, repeatDays: String, sound: String, vibrate: Boolean) {
        viewModelScope.launch {
            repository.insert(
                Alarm(
                    hour = hour,
                    minute = minute,
                    label = label,
                    isEnabled = true,
                    repeatDays = repeatDays,
                    soundName = sound,
                    vibrate = vibrate
                )
            )
        }
    }

    fun updateAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.update(alarm)
        }
    }

    fun toggleAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.update(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.delete(alarm)
        }
    }

    // Stopwatch State
    private val _stopwatchTime = MutableStateFlow(0L) // in milliseconds
    val stopwatchTime: StateFlow<Long> = _stopwatchTime.asStateFlow()

    private val _stopwatchRunning = MutableStateFlow(false)
    val stopwatchRunning: StateFlow<Boolean> = _stopwatchRunning.asStateFlow()

    private val _lapTimes = MutableStateFlow<List<Long>>(emptyList())
    val lapTimes: StateFlow<List<Long>> = _lapTimes.asStateFlow()

    private var stopwatchJob: Job? = null
    private var stopwatchStartTime = 0L
    private var stopwatchAccumulated = 0L

    fun startStopwatch() {
        if (_stopwatchRunning.value) return
        _stopwatchRunning.value = true
        stopwatchStartTime = SystemClock.elapsedRealtime()
        stopwatchJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                val elapsed = SystemClock.elapsedRealtime() - stopwatchStartTime
                _stopwatchTime.value = stopwatchAccumulated + elapsed
                delay(16) // tick around 60fps for hyper-fluid millimeter timer look
            }
        }
    }

    fun pauseStopwatch() {
        if (!_stopwatchRunning.value) return
        _stopwatchRunning.value = false
        stopwatchJob?.cancel()
        stopwatchAccumulated = _stopwatchTime.value
    }

    fun recordLap() {
        if (_stopwatchTime.value == 0L) return
        val currentLaps = _lapTimes.value.toMutableList()
        currentLaps.add(0, _stopwatchTime.value)
        _lapTimes.value = currentLaps
    }

    fun resetStopwatch() {
        _stopwatchRunning.value = false
        stopwatchJob?.cancel()
        stopwatchAccumulated = 0L
        _stopwatchTime.value = 0L
        _lapTimes.value = emptyList()
    }

    // Timer State
    private val _timerTotalDuration = MutableStateFlow(60L) // Default 1 min in seconds
    val timerTotalDuration: StateFlow<Long> = _timerTotalDuration.asStateFlow()

    private val _timerRemainingTime = MutableStateFlow(60L) // Remaining in seconds
    val timerRemainingTime: StateFlow<Long> = _timerRemainingTime.asStateFlow()

    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()

    private val _timerCompleted = MutableStateFlow(false)
    val timerCompleted: StateFlow<Boolean> = _timerCompleted.asStateFlow()

    private var timerJob: Job? = null

    fun setTimerDuration(seconds: Long) {
        if (_timerRunning.value) return
        _timerTotalDuration.value = seconds
        _timerRemainingTime.value = seconds
        _timerCompleted.value = false
    }

    fun startTimer() {
        if (_timerRunning.value) return
        if (_timerRemainingTime.value <= 0) {
            _timerRemainingTime.value = _timerTotalDuration.value
        }
        _timerRunning.value = true
        _timerCompleted.value = false
        timerJob = viewModelScope.launch(Dispatchers.Default) {
            var lastTick = System.currentTimeMillis()
            while (_timerRemainingTime.value > 0) {
                delay(200)
                val current = System.currentTimeMillis()
                if (current - lastTick >= 1000) {
                    val secondsPassed = (current - lastTick) / 1000
                    val newRemaining = (_timerRemainingTime.value - secondsPassed).coerceAtLeast(0)
                    _timerRemainingTime.value = newRemaining
                    lastTick += secondsPassed * 1000
                }
            }
            _timerRunning.value = false
            _timerCompleted.value = true
        }
    }

    fun pauseTimer() {
        if (!_timerRunning.value) return
        _timerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        _timerRunning.value = false
        timerJob?.cancel()
        _timerRemainingTime.value = _timerTotalDuration.value
        _timerCompleted.value = false
    }

    fun clearTimerOnCompletion() {
        _timerCompleted.value = false
    }

    // Core central ticker job updating current ZonedDateTime and checking alarms
    private var tickerJob: Job? = null

    fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                val now = ZonedDateTime.now()
                _currentTime.value = now

                // Check alarms every minute
                val currentMinute = now.minute
                if (currentMinute != lastCheckedMinute) {
                    lastCheckedMinute = currentMinute
                    alarmDismissedThisMinute = false
                }

                if (!alarmDismissedThisMinute) {
                    checkAlarms(now.hour, now.minute)
                }

                delay(100) // fast reaction and accurate updating of the analog second hand
            }
        }
    }

    private fun checkAlarms(hour: Int, minute: Int) {
        val activeAlarms = alarms.value.filter { it.isEnabled }
        val matchingAlarm = activeAlarms.find { it.hour == hour && it.minute == minute }
        if (matchingAlarm != null && _triggeredAlarm.value == null) {
            _triggeredAlarm.value = matchingAlarm
        }
    }

    fun dismissTriggeredAlarm() {
        _triggeredAlarm.value = null
        alarmDismissedThisMinute = true
    }

    fun snoozeTriggeredAlarm() {
        val triggered = _triggeredAlarm.value
        if (triggered != null) {
            _triggeredAlarm.value = null
            alarmDismissedThisMinute = true
            // Snooze adds 5 minutes
            viewModelScope.launch {
                val calendar = ZonedDateTime.now().plusMinutes(5)
                repository.insert(
                    Alarm(
                        hour = calendar.hour,
                        minute = calendar.minute,
                        label = "Snoozed: ${triggered.label}",
                        isEnabled = true,
                        repeatDays = "",
                        soundName = triggered.soundName,
                        vibrate = triggered.vibrate
                    )
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        stopwatchJob?.cancel()
        timerJob?.cancel()
    }
}
