package com.massa.bluetoothlesdk.domain.repository

import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import kotlinx.coroutines.flow.StateFlow

internal interface SensorRepository {
    val bondState: StateFlow<BondState>
    val connectionState: StateFlow<ConnectionState>

    suspend fun bond(): Result<Unit>
    suspend fun connect(): Result<GattConnection>
    suspend fun disconnect()

    // Simulator control
    fun pauseSimulatorGeneration()
    fun resumeSimulatorGeneration()
}
