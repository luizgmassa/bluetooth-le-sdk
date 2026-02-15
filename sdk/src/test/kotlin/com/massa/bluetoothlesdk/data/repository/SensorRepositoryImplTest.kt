package com.massa.bluetoothlesdk.data.repository

import com.massa.bluetoothlesdk.data.datasource.HailieSensor
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorGeneration
import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.domain.model.ActuationEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SensorRepositoryImplTest {

    private lateinit var mockDataSource: MockHailieSensor
    private lateinit var repository: SensorRepositoryImpl
    private lateinit var simulatorGeneration: SimulatorGeneration

    @Before
    fun setup() {
        mockDataSource = MockHailieSensor()
        simulatorGeneration = MockSimulatorGeneration()
        repository = SensorRepositoryImpl(mockDataSource, simulatorGeneration)
    }

    @Test
    fun `bond calls datasource bond`() = runBlocking {
        repository.bond()
        assertTrue(mockDataSource.bondCalled)
    }

    @Test
    fun `connect calls datasource connect`() = runBlocking {
        repository.connect()
        assertTrue(mockDataSource.connectCalled)
    }

    // Mock DataSource
    class MockHailieSensor : HailieSensor {
        override val bondState = MutableStateFlow(BondState.NONE)
        override val connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)

        var bondCalled = false
        var connectCalled = false

        override suspend fun bond(): Result<Unit> {
            bondCalled = true
            return Result.success(Unit)
        }

        override suspend fun connect(): Result<GattConnection> {
            connectCalled = true
            return Result.success(MockGattConnection())
        }

        override suspend fun disconnect() {}
    }

    class MockSimulatorGeneration : SimulatorGeneration {
        override fun pauseSimulatorGeneration() {}

        override fun resumeSimulatorGeneration() {}
    }

    class MockGattConnection : GattConnection {
        override suspend fun readEventCount(): Result<Int> {
            return Result.success(0)
        }

        override suspend fun readEvents(
            offset: Int,
            count: Int
        ): Result<List<ActuationEvent>> {
            return Result.success(emptyList())
        }

        override suspend fun acknowledgeEvents(upToOffset: Int): Result<Unit> {
            return Result.success(Unit)
        }
    }
}
