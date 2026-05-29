package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class Alarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: String = "", // e.g., "1,2,3,4,5" (Mon-Fri), empty means once
    val soundName: String = "Classic Ring",
    val vibrate: Boolean = true
) {
    fun formatTime(): String {
        val amPm = if (hour >= 12) "PM" else "AM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%02d:%02d %s", displayHour, minute, amPm)
    }

    val repeatDaysList: List<Int>
        get() = if (repeatDays.isEmpty()) emptyList() else repeatDays.split(",").mapNotNull { it.toIntOrNull() }
}
