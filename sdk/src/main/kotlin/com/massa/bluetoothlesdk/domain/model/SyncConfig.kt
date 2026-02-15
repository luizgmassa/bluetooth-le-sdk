package com.massa.bluetoothlesdk.domain.model

/**
 * Configuration parameters for the synchronization process.
 * All properties are mutable to allow the app to adjust them at runtime.
 */
data class SyncConfig(
    var maxRetries: Int = 3,
    var chunkSize: Int = 20,
    var bondingTimeoutMs: Long = 30000,
    var connectionTimeoutMs: Long = 15000,
    var syncTimeoutMs: Long = 60000
)
