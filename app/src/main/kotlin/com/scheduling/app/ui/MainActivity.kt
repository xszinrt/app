package com.scheduling.app.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.scheduling.app.databinding.ActivityMainBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: EventViewModel by viewModels()
    private lateinit var eventAdapter: EventAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }
    
    private fun setupRecyclerView() {
        eventAdapter = EventAdapter { event ->
            // Handle event click
        }
        binding.eventsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = eventAdapter
        }
    }
    
    private fun setupObservers() {
        // Observe all events
        viewModel.allEvents.observe(this, Observer { events ->
            eventAdapter.submitList(events)
        })
        
        // Observe event count
        viewModel.eventCount.observe(this, Observer { count ->
            binding.eventCountText.text = "إجمالي الأحداث: $count"
        })
        
        // Observe upcoming events
        val now = System.currentTimeMillis()
        viewModel.getUpcomingEvents(now).observe(this, Observer { events ->
            val nextEvent = events.firstOrNull()
            if (nextEvent != null) {
                binding.nextEventText.text = "الحدث التالي: ${nextEvent.title}"
            }
        })
    }
    
    private fun setupListeners() {
        binding.addEventButton.setOnClickListener {
            // Navigate to add event screen
        }
        
        binding.todayButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startOfDay = calendar.timeInMillis
            
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val endOfDay = calendar.timeInMillis
            
            viewModel.getEventsByDate(startOfDay, endOfDay).observe(this, Observer { events ->
                eventAdapter.submitList(events)
            })
        }
    }
}
