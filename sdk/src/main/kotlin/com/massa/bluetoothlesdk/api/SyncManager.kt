package com.massa.bluetoothlesdk.api

import com.massa.bluetoothlesdk.domain.model.ActuationEvent
import com.massa.bluetoothlesdk.domain.model.SyncStatus
import com.massa.bluetoothlesdk.domain.model.SyncConfig
import com.massa.bluetoothlesdk.domain.usecase.SyncDataUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Public API for the Bluetooth Sync SDK.
 * This class is Hilt-ready and can be injected into Apps using @Inject.
 */
@Singleton
class SyncManager @Inject internal constructor(
    private val syncUseCase: SyncDataUseCase,
    /**
     * The configuration instance used by the SDK. 
     * The app can modify its properties directly.
     */
    val config: SyncConfig
) {
    private val syncMutex = Mutex()

    /**
     * Observes the current synchronization status.
     */
    val status: StateFlow<SyncStatus> = syncUseCase.status

    /**
     * Starts the synchronization process.
     * This method is thread-safe and strictly prevents parallel executions 
     * using a Mutex to avoid race conditions.
     */
    suspend fun sync(): Result<List<ActuationEvent>> {
        // Immediate check to avoid waiting for the lock if already running
        if (syncMutex.isLocked) {
            return Result.failure(IllegalStateException("A synchronization task is already running."))
        }

        return syncMutex.withLock {
            // Double-check status inside the lock to be absolutely safe
            if (status.value is SyncStatus.Syncing || 
                status.value == SyncStatus.Bonding || 
                status.value == SyncStatus.Connecting) {
                return Result.failure(IllegalStateException("A synchronization task is already running."))
            }
            
            syncUseCase.execute()
        }
    }
}
