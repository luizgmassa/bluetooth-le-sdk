package com.massa.bluetoothlesdk.data.model

import com.massa.bluetoothlesdk.domain.model.ActuationEvent

/**
 * Represents an active GATT connection to the sensor.
 * Operations here are only possible while connected.
 */
interface GattConnection {
    suspend fun readEventCount(): Result<Int>
    suspend fun readEvents(offset: Int, count: Int): Result<List<ActuationEvent>>
    suspend fun acknowledgeEvents(upToOffset: Int): Result<Unit>
}