package com.scheduling.app.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface ReminderDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: Reminder): Long
    
    @Update
    suspend fun update(reminder: Reminder)
    
    @Delete
    suspend fun delete(reminder: Reminder)
    
    @Query("SELECT * FROM reminders WHERE eventId = :eventId")
    fun getRemindersByEvent(eventId: Long): LiveData<List<Reminder>>
    
    @Query("SELECT * FROM reminders WHERE isNotified = 0 AND reminderTime <= :currentTime ORDER BY reminderTime ASC")
    fun getPendingReminders(currentTime: Long): LiveData<List<Reminder>>
    
    @Query("UPDATE reminders SET isNotified = 1, notifiedAt = :notifiedAt WHERE id = :reminderId")
    suspend fun markAsNotified(reminderId: Long, notifiedAt: Long)
    
    @Query("DELETE FROM reminders WHERE eventId = :eventId")
    suspend fun deleteByEventId(eventId: Long)
}
