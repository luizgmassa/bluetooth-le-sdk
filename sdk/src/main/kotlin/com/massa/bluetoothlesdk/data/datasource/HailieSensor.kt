package com.massa.bluetoothlesdk.data.datasource

import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.data.model.GattConnection
import kotlinx.coroutines.flow.StateFlow

internal interface HailieSensor {
    val bondState: StateFlow<BondState>
    val connectionState: StateFlow<ConnectionState>
    
    suspend fun bond(): Result<Unit>
    suspend fun connect(): Result<GattConnection>
    suspend fun disconnect()
}
