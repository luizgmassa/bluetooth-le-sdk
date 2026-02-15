package com.massa.bluetoothlesdk.data.datasource.devicemock

import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.data.datasource.HailieSensor
import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.domain.model.ActuationEvent
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of the data source interfaces that delegates to the simulator.
 * In a real scenario, this would interact with the Android Bluetooth Stack.
 */
@Singleton
internal class HailieSensorImpl @Inject constructor(
    private val deviceSimulator: HailieSensorSimulator
) : HailieSensor, GattConnection, SimulatorGeneration {

    override val bondState: StateFlow<BondState> = deviceSimulator.bondState
    override val connectionState: StateFlow<ConnectionState> = deviceSimulator.connectionState

    override suspend fun bond(): Result<Unit> {
        return deviceSimulator.simulateBonding()
    }

    override suspend fun connect(): Result<GattConnection> {
        return deviceSimulator.simulateConnection()
    }

    override suspend fun disconnect() {
        deviceSimulator.simulateDisconnection()
    }

    override suspend fun readEventCount(): Result<Int> {
        return deviceSimulator.getEventCount()
    }

    override suspend fun readEvents(offset: Int, count: Int): Result<List<ActuationEvent>> {
        return deviceSimulator.readEvents(offset, count)
    }

    override suspend fun acknowledgeEvents(upToOffset: Int): Result<Unit> {
        return deviceSimulator.acknowledgeEvents(upToOffset)
    }

    override fun pauseSimulatorGeneration() {
        deviceSimulator.pauseEventGeneration()
    }

    override fun resumeSimulatorGeneration() {
        deviceSimulator.resumeEventGeneration()
    }
}
