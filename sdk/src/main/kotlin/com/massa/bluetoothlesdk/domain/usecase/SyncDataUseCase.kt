package com.massa.bluetoothlesdk.domain.usecase

import com.massa.bluetoothlesdk.data.datasource.devicemock.DebugEventManager
import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.domain.model.*
import com.massa.bluetoothlesdk.domain.repository.SensorRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import kotlin.math.pow

internal class SyncDataUseCase @Inject constructor(
    private val repository: SensorRepository,
    private val config: SyncConfig,
    private val debugEventManager: DebugEventManager
) {
    private val _status = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    suspend fun execute(): Result<List<ActuationEvent>> {
        debugEventManager.logEvent("SDK", "Starting execution...")
        // Pause simulator generation when sync starts
        repository.pauseSimulatorGeneration()
        
        return try {
            _status.value = SyncStatus.Idle

            ensureBonded()
            _status.value = SyncStatus.Bonded

            val connection = connectWithRetry()
            _status.value = SyncStatus.Connected

            val events = performSync(connection)

            disconnectGracefully()

            _status.value = SyncStatus.Completed
            debugEventManager.logEvent("SDK", "Execution completed successfully. Total events: ${events.size}")
            Result.success(events)
        } catch (e: Exception) {
            debugEventManager.logEvent("SDK", "Execution failed: ${e.message}")
            _status.value = SyncStatus.Failed(e)
            // Ensure we try to disconnect even on failure
            repository.disconnect()
            _status.value = SyncStatus.Disconnected
            Result.failure(e)
        } finally {
            // Resume simulator generation when sync ends
            repository.resumeSimulatorGeneration()
        }
    }

    private suspend fun ensureBonded() {
        if (repository.bondState.value == BondState.BONDED) {
            debugEventManager.logEvent("SDK", "Device already bonded.")
            return
        }

        retryWithBackoff("Bonding") {
            withTimeout(config.bondingTimeoutMs) {
                debugEventManager.logEvent("SDK", "Requesting bonding...")
                _status.value = SyncStatus.Bonding
                repository.bond().getOrThrow()
                
                // Wait for the state to actually transition to BONDED
                repository.bondState.first { it == BondState.BONDED }
                debugEventManager.logEvent("SDK", "Bonding confirmed.")
            }
        }
    }

    private suspend fun connectWithRetry(): GattConnection {
        return retryWithBackoff("Connection") {
            withTimeout(config.connectionTimeoutMs) {
                debugEventManager.logEvent("SDK", "Requesting connection...")
                _status.value = SyncStatus.Connecting
                // Wait for the state to actually transition to CONNECTED
                val connection = repository.connect().getOrThrow()
                repository.connectionState.first { it == ConnectionState.CONNECTED }
                debugEventManager.logEvent("SDK", "Connection confirmed.")
                connection
            }
        }
    }

    private suspend fun performSync(connection: GattConnection): List<ActuationEvent> = withTimeout(config.syncTimeoutMs) {
        debugEventManager.logEvent("SDK", "Starting data synchronization...")
        
        val totalEventsToSync = connection.readEventCount().getOrThrow()
        debugEventManager.logEvent("SDK", "Device reports $totalEventsToSync events available.")
        
        if (totalEventsToSync == 0) {
            debugEventManager.logEvent("SDK", "No events to sync.")
            return@withTimeout emptyList()
        }

        val allEvents = mutableListOf<ActuationEvent>()
        var syncedInThisSession = 0

        // We continue until we have synced all events that were reported at the start
        while (syncedInThisSession < totalEventsToSync) {
            val countToRead = minOf(config.chunkSize, totalEventsToSync - syncedInThisSession)
            _status.value = SyncStatus.Syncing
            
            // IMPORTANT: We always use offset 0 because the device removes/hides 
            // acknowledged events from the pending queue. 
            // So the "next" events are always at the front of the queue.
            debugEventManager.logEvent("SDK", "Syncing chunk: offset=0, count=$countToRead (Progress: $syncedInThisSession/$totalEventsToSync)")

            val chunk = connection.readEvents(0, countToRead).getOrThrow()
            
            if (chunk.isEmpty()) {
                debugEventManager.logEvent("SDK", "Error: Device returned 0 events but $totalEventsToSync were expected. Aborting.")
                throw Exception("Sync protocol error: No data received for expected chunk")
            }

            allEvents.addAll(chunk)
            
            debugEventManager.logEvent("SDK", "Acknowledging ${chunk.size} events...")
            connection.acknowledgeEvents(chunk.size).getOrThrow()
            
            syncedInThisSession += chunk.size
        }
        
        debugEventManager.logEvent("SDK", "Sync finished. Total synced: ${allEvents.size}")
        allEvents
    }

    private suspend fun disconnectGracefully() {
        debugEventManager.logEvent("SDK", "Disconnecting gracefully...")
        _status.value = SyncStatus.Disconnecting
        repository.disconnect()
        // Wait for the state to transition to DISCONNECTED
        repository.connectionState.first { it == ConnectionState.DISCONNECTED }
        _status.value = SyncStatus.Disconnected
        debugEventManager.logEvent("SDK", "Disconnected.")
    }

    private suspend fun <T> retryWithBackoff(label: String, block: suspend () -> T): T {
        var lastException: Exception? = null
        for (attempt in 0 until config.maxRetries) {
            try {
                if (attempt > 0) {
                    debugEventManager.logEvent("SDK", "Retrying $label (attempt ${attempt + 1}/${config.maxRetries})...")
                }
                return block()
            } catch (e: Exception) {
                lastException = e
                debugEventManager.logEvent("SDK", "$label attempt ${attempt + 1} failed: ${e.message}")
                if (attempt < config.maxRetries - 1) {
                    val delayMs = 2.0.pow(attempt).toLong() * 1000
                    delay(delayMs)
                }
            }
        }
        throw lastException ?: RuntimeException("$label failed after ${config.maxRetries} attempts")
    }
}
