package com.scheduling.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = Event::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val minutesBefore: Int,
    val reminderTime: Long,
    val isNotified: Boolean = false,
    val notifiedAt: Long? = null
)

enum class ReminderType {
    MINUTES_15, MINUTES_30, HOUR_1, DAY_1
}
