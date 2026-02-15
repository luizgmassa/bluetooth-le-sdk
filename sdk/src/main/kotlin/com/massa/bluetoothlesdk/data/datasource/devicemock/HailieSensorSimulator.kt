package com.massa.bluetoothlesdk.data.datasource.devicemock

import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.domain.model.ActuationEvent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.map

/**
 * Simulates the behavior of a Hailie device with Bluetooth.
 * This is the "server side" - the physical sensor that stores and sends data.
 */
@Singleton
class HailieSensorSimulator @Inject constructor(
    private val config: SimulatorConfig,
    private val eventGenerator: HailieSensorEventGenerator,
    private val debugEventManager: DebugEventManager
) : GattConnection {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _state = MutableStateFlow(SimulatedDeviceState())

    private val _bondState = MutableStateFlow(BondState.NONE)
    val bondState: StateFlow<BondState> = _bondState.asStateFlow()

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private var eventGenerationJob: Job? = null
    private var isGenerationPaused = false

    init {
        debugEventManager.logEvent("SIMULATOR", "Initializing simulator...")
        // Initialize with some example events
        val initialEvents = eventGenerator.generateHistoricalData(daysOfHistory = 7, eventsPerDay = 2)
        updateState { copy(pendingEvents = initialEvents.map { SimulatedActuationEvent(it) }) }
        debugEventManager.logEvent("SIMULATOR", "Loaded ${initialEvents.size} historical events.")

        // Start automatic event generation if configured
        if (config.generateEventsAutomatically) {
            startAutomaticEventGeneration()
        }
    }

    /**
     * Simulates the Bluetooth bonding process.
     */
    suspend fun simulateBonding(): Result<Unit> = withContext(Dispatchers.Default) {
        debugEventManager.logEvent("SIMULATOR", "Starting bonding process (Mode: ${config.behavior})...")
        return@withContext try {
            // Check behavior mode
            if (config.behavior == SimulatorBehavior.BONDING_FAILURE) {
                _bondState.value = BondState.BONDING
                delay(config.bondingDelayMs / 2)
                _bondState.value = BondState.NONE
                debugEventManager.logEvent("SIMULATOR", "Bonding failed (Manual Mode).")
                return@withContext Result.failure(Exception("Bonding failed: Device rejected pairing"))
            }

            if (config.behavior == SimulatorBehavior.TIMEOUT) {
                debugEventManager.logEvent("SIMULATOR", "Simulating timeout during bonding...")
                delay(60000) // Long delay to trigger SDK timeout
            }

            // Simulate successful process
            _bondState.value = BondState.BONDING
            delay(config.bondingDelayMs)
            _bondState.value = BondState.BONDED
            updateState { copy(isBonded = true) }
            debugEventManager.logEvent("SIMULATOR", "Bonding successful.")
            Result.success(Unit)
        } catch (e: Exception) {
            debugEventManager.logEvent("SIMULATOR", "Bonding error: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Simulates the GATT connection process.
     */
    suspend fun simulateConnection(): Result<GattConnection> = withContext(Dispatchers.Default) {
        debugEventManager.logEvent("SIMULATOR", "Starting connection process (Mode: ${config.behavior})...")
        if (_bondState.value != BondState.BONDED) return@withContext Result.failure(Exception("Not bonded"))

        if (config.behavior == SimulatorBehavior.CONNECTION_FAILURE) {
            _connectionState.value = ConnectionState.CONNECTING
            delay(config.connectionDelayMs / 2)
            _connectionState.value = ConnectionState.DISCONNECTED
            return@withContext Result.failure(Exception("Connection failed"))
        }
        if (config.behavior == SimulatorBehavior.TIMEOUT) delay(60000)

        _connectionState.value = ConnectionState.CONNECTING
        delay(config.connectionDelayMs)
        _connectionState.value = ConnectionState.CONNECTED
        updateState { copy(isConnected = true) }
        Result.success(this@HailieSensorSimulator)
    }

    /**
     * Simulates disconnection.
     */
    suspend fun simulateDisconnection() = withContext(Dispatchers.Default) {
        debugEventManager.logEvent("SIMULATOR", "Disconnecting...")
        _connectionState.value = ConnectionState.DISCONNECTING
        delay(config.disconnectionDelayMs)
        _connectionState.value = ConnectionState.DISCONNECTED
        updateState { copy(isConnected = false) }
        debugEventManager.logEvent("SIMULATOR", "Disconnected.")
    }

    /**
     * Returns the number of pending events.
     */
    suspend fun getEventCount(): Result<Int> = withContext(Dispatchers.Default) {
        return@withContext try {
            if (_connectionState.value != ConnectionState.CONNECTED) {
                return@withContext Result.failure(Exception("Device not connected"))
            }

            delay(config.eventReadDelayMs)
            val count = _state.value.pendingEvents.count { !it.isAcknowledged }
            debugEventManager.logEvent("SIMULATOR", "Reporting $count pending events.")
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun readEventCount(): Result<Int> = withContext(Dispatchers.Default) {
        if (_connectionState.value != ConnectionState.CONNECTED) return@withContext Result.failure(Exception("Not connected"))
        delay(config.eventReadDelayMs)
        val count = _state.value.pendingEvents.count { !it.isAcknowledged }
        Result.success(count)
    }

    override suspend fun readEvents(offset: Int, count: Int): Result<List<ActuationEvent>> = withContext(Dispatchers.Default) {
        if (_connectionState.value != ConnectionState.CONNECTED) return@withContext Result.failure(Exception("Not connected"))
        if (config.behavior == SimulatorBehavior.SYNC_FAILURE) return@withContext Result.failure(Exception("Sync failed"))
        if (config.behavior == SimulatorBehavior.SYNC_TIMEOUT) delay(60000)

        delay(config.eventReadDelayMs)
        val unacknowledgedEvents = _state.value.pendingEvents.filter { !it.isAcknowledged }
        val events = unacknowledgedEvents.drop(offset).take(count).map { it.event }
        Result.success(events)
    }

    override suspend fun acknowledgeEvents(upToOffset: Int): Result<Unit> = withContext(Dispatchers.Default) {
        if (_connectionState.value != ConnectionState.CONNECTED) return@withContext Result.failure(Exception("Not connected"))
        delay(config.acknowledgeDelayMs)
        var acknowledgedCount = 0
        val updatedEvents = _state.value.pendingEvents.map { event ->
            if (!event.isAcknowledged && acknowledgedCount < upToOffset) {
                acknowledgedCount++
                event.copy(isAcknowledged = true)
            } else event
        }
        updateState { copy(pendingEvents = updatedEvents) }
        Result.success(Unit)
    }

    /**
     * Adds a new event to the device (simulates new inhaler usage).
     */
    fun addNewEvent(event: ActuationEvent) {
        updateState {
            val newList = pendingEvents + SimulatedActuationEvent(event, isAcknowledged = false)
            debugEventManager.logEvent("SIMULATOR", "Event added. Queue size: ${newList.count { !it.isAcknowledged }}")
            copy(pendingEvents = newList)
        }
    }

    /**
     * Starts automatic event generation.
     */
    private fun startAutomaticEventGeneration() {
        debugEventManager.logEvent("SIMULATOR", "Starting automatic event generation.")
        eventGenerationJob = scope.launch {
            while (isActive) {
                delay(2000)
                if (!isGenerationPaused) {
                    val newEvent = eventGenerator.generateSingleEvent()
                    addNewEvent(newEvent)
                }
            }
        }
    }

    /**
     * Pauses automatic event generation.
     */
    fun pauseEventGeneration() {
        if (!isGenerationPaused) {
            isGenerationPaused = true
            debugEventManager.logEvent("SIMULATOR", "Event generation paused.")
        }
    }

    /**
     * Resumes automatic event generation.
     */
    fun resumeEventGeneration() {
        if (isGenerationPaused) {
            isGenerationPaused = false
            debugEventManager.logEvent("SIMULATOR", "Event generation resumed.")
        }
    }

    private fun updateState(update: SimulatedDeviceState.() -> SimulatedDeviceState) {
        _state.value = _state.value.update()
    }
}
