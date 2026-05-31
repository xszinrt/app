package com.scheduling.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.scheduling.app.data.Event
import com.scheduling.app.data.EventRepository
import com.scheduling.app.data.Reminder
import kotlinx.coroutines.launch

class EventViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = EventRepository(application)
    
    // Events
    val allEvents: LiveData<List<Event>> = repository.getAllEvents()
    val eventCount: LiveData<Int> = repository.getEventCount()
    
    private val _selectedEvent = MutableLiveData<Event?>()
    val selectedEvent: LiveData<Event?> = _selectedEvent
    
    private val _eventSaved = MutableLiveData<Boolean>()
    val eventSaved: LiveData<Boolean> = _eventSaved
    
    private val _eventDeleted = MutableLiveData<Boolean>()
    val eventDeleted: LiveData<Boolean> = _eventDeleted
    
    // Reminders
    private val _reminders = MutableLiveData<List<Reminder>>()
    val reminders: LiveData<List<Reminder>> = _reminders
    
    fun getEventsByDate(startOfDay: Long, endOfDay: Long): LiveData<List<Event>> =
        repository.getEventsByDate(startOfDay, endOfDay)
    
    fun getUpcomingEvents(timestamp: Long): LiveData<List<Event>> =
        repository.getUpcomingEvents(timestamp)
    
    fun insertEvent(event: Event) {
        viewModelScope.launch {
            try {
                repository.insertEvent(event)
                _eventSaved.value = true
            } catch (e: Exception) {
                _eventSaved.value = false
            }
        }
    }
    
    fun updateEvent(event: Event) {
        viewModelScope.launch {
            try {
                repository.updateEvent(event)
                _eventSaved.value = true
            } catch (e: Exception) {
                _eventSaved.value = false
            }
        }
    }
    
    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            try {
                repository.deleteEvent(event)
                _eventDeleted.value = true
            } catch (e: Exception) {
                _eventDeleted.value = false
            }
        }
    }
    
    fun loadEvent(eventId: Long) {
        viewModelScope.launch {
            val event = repository.getEventById(eventId)
            _selectedEvent.value = event
        }
    }
    
    fun insertReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.insertReminder(reminder)
        }
    }
    
    fun loadReminders(eventId: Long) {
        viewModelScope.launch {
            repository.getRemindersByEvent(eventId).observeForever { reminders ->
                _reminders.value = reminders
            }
        }
    }
}
