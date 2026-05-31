package com.scheduling.app.data

import android.content.Context
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EventRepository(context: Context) {
    
    private val db = AppDatabase.getInstance(context)
    private val eventDao = db.eventDao()
    private val reminderDao = db.reminderDao()
    
    // Events
    fun getAllEvents(): LiveData<List<Event>> = eventDao.getAllEvents()
    
    fun getEventsByDate(startOfDay: Long, endOfDay: Long): LiveData<List<Event>> =
        eventDao.getEventsByDate(startOfDay, endOfDay)
    
    fun getNextEvent(timestamp: Long): LiveData<Event?> = eventDao.getNextEvent(timestamp)
    
    fun getUpcomingEvents(timestamp: Long): LiveData<List<Event>> =
        eventDao.getUpcomingEvents(timestamp)
    
    fun getEventCount(): LiveData<Int> = eventDao.getEventCount()
    
    suspend fun insertEvent(event: Event): Long = withContext(Dispatchers.IO) {
        eventDao.insert(event)
    }
    
    suspend fun updateEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.update(event)
    }
    
    suspend fun deleteEvent(event: Event) = withContext(Dispatchers.IO) {
        reminderDao.deleteByEventId(event.id)
        eventDao.delete(event)
    }
    
    suspend fun getEventById(id: Long): Event? = withContext(Dispatchers.IO) {
        eventDao.getById(id)
    }
    
    // Reminders
    fun getRemindersByEvent(eventId: Long): LiveData<List<Reminder>> =
        reminderDao.getRemindersByEvent(eventId)
    
    fun getPendingReminders(currentTime: Long): LiveData<List<Reminder>> =
        reminderDao.getPendingReminders(currentTime)
    
    suspend fun insertReminder(reminder: Reminder): Long = withContext(Dispatchers.IO) {
        reminderDao.insert(reminder)
    }
    
    suspend fun markReminderAsNotified(reminderId: Long) = withContext(Dispatchers.IO) {
        reminderDao.markAsNotified(reminderId, System.currentTimeMillis())
    }
    
    suspend fun deleteReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        reminderDao.delete(reminder)
    }
}
