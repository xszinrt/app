package com.scheduling.app.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface EventDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: Event): Long
    
    @Update
    suspend fun update(event: Event)
    
    @Delete
    suspend fun delete(event: Event)
    
    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: Long): Event?
    
    @Query("SELECT * FROM events ORDER BY startTime ASC")
    fun getAllEvents(): LiveData<List<Event>>
    
    @Query("SELECT * FROM events WHERE startTime >= :startOfDay AND startTime < :endOfDay ORDER BY startTime ASC")
    fun getEventsByDate(startOfDay: Long, endOfDay: Long): LiveData<List<Event>>
    
    @Query("SELECT * FROM events WHERE startTime >= :timestamp ORDER BY startTime ASC LIMIT 1")
    fun getNextEvent(timestamp: Long): LiveData<Event?>
    
    @Query("SELECT * FROM events WHERE isRecurring = 1")
    fun getRecurringEvents(): LiveData<List<Event>>
    
    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("SELECT COUNT(*) FROM events")
    fun getEventCount(): LiveData<Int>
    
    @Query("SELECT * FROM events WHERE isCompleted = 0 AND startTime >= :timestamp ORDER BY startTime ASC")
    fun getUpcomingEvents(timestamp: Long): LiveData<List<Event>>
}
