package com.massa.bluetoothlesdk.data.datasource.devicemock

import com.massa.bluetoothlesdk.domain.model.ActuationEvent
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Generates realistic actuation events to simulate Hailie sensor usage.
 */
@Singleton
class HailieSensorEventGenerator @Inject constructor() {

    private val random = Random(System.currentTimeMillis())

    private var eventIdCounter = 0L

    /**
     * Generates a single event with realistic data.
     */
    fun generateSingleEvent(timestampMs: Long = System.currentTimeMillis()): ActuationEvent {
        val puffs = random.nextInt(1, 4) // Typical: 1-3 puffs
        return ActuationEvent(
            id = generateEventId(),
            timestamp = Instant.ofEpochMilli(timestampMs),
            deviceId = "HAILIE_SENSOR_001",
            puffs = puffs
        )
    }

    /**
     * Generates events with a normal usage pattern (distributed throughout the day).
     */
    fun generateNormalPattern(
        eventCount: Int = 3,
        dayOffsetMs: Long = 0
    ): List<ActuationEvent> {
        val now = System.currentTimeMillis() + dayOffsetMs
        return listOf(
            // Morning (7-9h)
            generateSingleEvent(now - 14400000 + random.nextLong(0, 7200000)),
            // Afternoon (12-14h)
            generateSingleEvent(now - 7200000 + random.nextLong(0, 7200000)),
            // Evening (20-22h)
            generateSingleEvent(now + random.nextLong(0, 7200000))
        ).take(eventCount)
    }

    /**
     * Generates a complete history of events to simulate a patient with accumulated data.
     */
    fun generateHistoricalData(
        daysOfHistory: Int = 30,
        eventsPerDay: Int = 2
    ): List<ActuationEvent> {
        val events = mutableListOf<ActuationEvent>()
        val now = System.currentTimeMillis()

        for (dayOffset in 0 until daysOfHistory) {
            val dayStartMs = now - (86400000L * dayOffset)
            val dayEvents = generateNormalPattern(
                eventCount = eventsPerDay,
                dayOffsetMs = dayStartMs - now
            )
            events.addAll(dayEvents)
        }

        return events.sortedByDescending { it.timestamp }
    }

    private fun generateEventId(): String {
        return "EVENT_${System.currentTimeMillis()}_${eventIdCounter++}"
    }
}
