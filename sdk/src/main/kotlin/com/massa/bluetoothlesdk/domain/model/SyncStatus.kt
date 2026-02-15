package com.massa.bluetoothlesdk.domain.model

sealed class SyncStatus {
    object Idle : SyncStatus()
    object Bonding : SyncStatus()
    object Bonded : SyncStatus()
    object Connecting : SyncStatus()
    object Connected : SyncStatus()
    object Syncing : SyncStatus()
    object Disconnecting : SyncStatus()
    object Disconnected : SyncStatus()
    object Completed : SyncStatus()
    data class Failed(val error: Throwable) : SyncStatus()
    object AlreadyInProgress : SyncStatus()
}
