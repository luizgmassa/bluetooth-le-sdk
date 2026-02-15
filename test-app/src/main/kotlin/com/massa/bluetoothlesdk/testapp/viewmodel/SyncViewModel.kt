package com.massa.bluetoothlesdk.testapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.massa.bluetoothlesdk.api.SyncManager
import com.massa.bluetoothlesdk.data.datasource.devicemock.DebugEventManager
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorBehavior
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorConfig
import com.massa.bluetoothlesdk.domain.model.SyncStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SyncUiState(
    val maxRetries: Int = 3,
    val chunkSize: Int = 20,
    val bondingTimeoutMs: Long = 30000,
    val connectionTimeoutMs: Long = 15000,
    val syncTimeoutMs: Long = 60000,
    val isSyncing: Boolean = false,
    val syncStatus: String = "Idle",
    val bondState: String = "NONE",
    val connectionState: String = "DISCONNECTED",
    val errorMessage: String = "",
    val events: List<String> = emptyList(),
    val simulatorBehavior: SimulatorBehavior = SimulatorBehavior.NORMAL
)

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val syncManager: SyncManager,
    private val debugEventManager: DebugEventManager,
    private val simulatorConfig: SimulatorConfig
) : ViewModel() {

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    init {
        // Observe sync status changes
        viewModelScope.launch {
            syncManager.status.collect { status ->
                updateStatusFromSyncStatus(status)
            }
        }

        // Observe debug events from SDK and Simulator
        viewModelScope.launch {
            debugEventManager.events.collect { debugEvent ->
                addEvent(debugEvent)
            }
        }
        
        // Initialize UI state with current simulator behavior
        _uiState.update { it.copy(simulatorBehavior = simulatorConfig.behavior) }
    }

    fun updateMaxRetries(value: Int) {
        syncManager.config.maxRetries = value
        _uiState.update { it.copy(maxRetries = value) }
    }

    fun updateChunkSize(value: Int) {
        syncManager.config.chunkSize = value
        _uiState.update { it.copy(chunkSize = value) }
    }

    fun updateBondingTimeout(value: Long) {
        syncManager.config.bondingTimeoutMs = value
        _uiState.update { it.copy(bondingTimeoutMs = value) }
    }

    fun updateConnectionTimeout(value: Long) {
        syncManager.config.connectionTimeoutMs = value
        _uiState.update { it.copy(connectionTimeoutMs = value) }
    }

    fun updateSyncTimeout(value: Long) {
        syncManager.config.syncTimeoutMs = value
        _uiState.update { it.copy(syncTimeoutMs = value) }
    }
    
    fun updateSimulatorBehavior(behavior: SimulatorBehavior) {
        simulatorConfig.behavior = behavior
        _uiState.update { it.copy(simulatorBehavior = behavior) }
        debugEventManager.logEvent("UI", "Simulator behavior changed to $behavior")
    }

    fun startSync() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, errorMessage = "") }
            
            val result = syncManager.sync()
            
            result.onSuccess { events ->
                _uiState.update { it.copy(isSyncing = false) }
            }
            
            result.onFailure { error ->
                val errorMsg = error.message ?: "Unknown error"
                _uiState.update { 
                    it.copy(
                        isSyncing = false,
                        errorMessage = errorMsg
                    ) 
                }
            }
        }
    }

    fun cancelSync() {
        _uiState.update { it.copy(isSyncing = false) }
    }

    private fun updateStatusFromSyncStatus(status: SyncStatus) {
        val statusString = when (status) {
            is SyncStatus.Idle -> "Idle"
            is SyncStatus.Bonding -> "Bonding"
            is SyncStatus.Bonded -> "Bonded"
            is SyncStatus.Connecting -> "Connecting"
            is SyncStatus.Connected -> "Connected"
            is SyncStatus.Syncing -> "Syncing"
            is SyncStatus.Disconnecting -> "Disconnecting"
            is SyncStatus.Disconnected -> "Disconnected"
            is SyncStatus.Completed -> "Completed"
            is SyncStatus.Failed -> {
                _uiState.update { it.copy(errorMessage = status.error.message ?: "Unknown error") }
                "Failed"
            }
            is SyncStatus.AlreadyInProgress -> "Already In Progress"
        }
        
        _uiState.update { it.copy(syncStatus = statusString) }
    }

    private fun addEvent(message: String) {
        _uiState.update { 
            it.copy(events = (it.events + message).takeLast(200)) // Keep last 200 events
        }
    }
}
