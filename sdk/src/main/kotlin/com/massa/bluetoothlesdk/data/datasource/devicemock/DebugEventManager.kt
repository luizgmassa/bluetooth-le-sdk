package com.massa.bluetoothlesdk.data.datasource.devicemock

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for debug events across the SDK and Simulator.
 * Allows the UI to observe internal actions for debugging purposes.
 */
@Singleton
class DebugEventManager @Inject constructor() {
    private val _events = MutableSharedFlow<String>(replay = 10)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    /**
     * Logs a new debug event.
     * @param tag The source of the event (e.g., "SDK", "SIMULATOR").
     * @param message The debug message.
     */
    fun logEvent(tag: String, message: String) {
        val timestamp = timeFormat.format(Date())
        val formattedMessage = "[$timestamp] [$tag] $message"
        _events.tryEmit(formattedMessage)
    }
}