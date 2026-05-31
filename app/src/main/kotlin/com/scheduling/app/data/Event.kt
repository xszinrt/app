package com.scheduling.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val startTime: Long,
    val endTime: Long,
    val reminderMinutes: Int = 15,
    val isRecurring: Boolean = false,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val color: Int = 0xFF2196F3.toInt(),
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class RecurrenceType {
    NONE, DAILY, WEEKLY, MONTHLY
}

data class EventWithReminders(
    val event: Event,
    val reminders: List<Reminder>
)
