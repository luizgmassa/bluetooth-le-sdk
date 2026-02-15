package com.massa.bluetoothlesdk.data.repository

import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.data.datasource.HailieSensor
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorGeneration
import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.domain.repository.SensorRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SensorRepositoryImpl @Inject constructor(
    private val sensor: HailieSensor,
    private val simulatorGeneration: SimulatorGeneration
) : SensorRepository {

    override val bondState: StateFlow<BondState> = sensor.bondState
    override val connectionState: StateFlow<ConnectionState> = sensor.connectionState

    override suspend fun bond(): Result<Unit> = sensor.bond()

    override suspend fun connect(): Result<GattConnection> = sensor.connect()

    override suspend fun disconnect() = sensor.disconnect()

    override fun pauseSimulatorGeneration() = simulatorGeneration.pauseSimulatorGeneration()

    override fun resumeSimulatorGeneration() = simulatorGeneration.resumeSimulatorGeneration()
}
