package com.massa.bluetoothlesdk.domain.usecase

import com.massa.bluetoothlesdk.data.datasource.devicemock.DebugEventManager
import com.massa.bluetoothlesdk.data.model.GattConnection
import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.domain.model.*
import com.massa.bluetoothlesdk.domain.repository.SensorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class SyncDataUseCaseTest {

    private lateinit var mockRepository: MockSensorRepository
    private lateinit var debugEventManager: DebugEventManager
    private lateinit var useCase: SyncDataUseCase
    private val config = SyncConfig(
        maxRetries = 2,
        bondingTimeoutMs = 100,
        connectionTimeoutMs = 100,
        syncTimeoutMs = 100
    )

    @Before
    fun setup() {
        mockRepository = MockSensorRepository()
        debugEventManager = DebugEventManager()
        useCase = SyncDataUseCase(mockRepository, config, debugEventManager)
    }

    @Test
    fun `execute transitions through all states correctly`() = runTest {
        mockRepository.events = listOf(ActuationEvent("1", Instant.now(), "dev", 1))
        val result = useCase.execute()
        assertTrue(result.isSuccess)
        assertEquals(SyncStatus.Completed, useCase.status.value)
        assertTrue(mockRepository.bondCalled)
        assertTrue(mockRepository.connectCalled)
        assertTrue(mockRepository.pauseCalled)
    }

    @Test
    fun `execute fails on connection failure`() = runTest {
        mockRepository.shouldFailConnection = true
        val result = useCase.execute()
        assertTrue(result.isFailure)
        assertTrue(useCase.status.value is SyncStatus.Disconnected)
    }

    class MockSensorRepository : SensorRepository {
        override val bondState = MutableStateFlow(BondState.NONE)
        override val connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)

        var bondCalled = false
        var connectCalled = false
        var pauseCalled = false
        var resumeCalled = false
        var shouldFailConnection = false
        var events = emptyList<ActuationEvent>()

        override suspend fun bond(): Result<Unit> {
            bondCalled = true
            bondState.value = BondState.BONDED
            return Result.success(Unit)
        }

        override suspend fun connect(): Result<GattConnection> {
            connectCalled = true
            if (shouldFailConnection) return Result.failure(Exception("Connection failed"))
            connectionState.value = ConnectionState.CONNECTED
            return Result.success(MockGattConnection(events))
        }

        override suspend fun disconnect() {
            connectionState.value = ConnectionState.DISCONNECTED
        }

        override fun pauseSimulatorGeneration() { pauseCalled = true }
        override fun resumeSimulatorGeneration() { resumeCalled = true }
    }

    class MockGattConnection(private val events: List<ActuationEvent>) : GattConnection {
        override suspend fun readEventCount(): Result<Int> = Result.success(events.size)
        override suspend fun readEvents(offset: Int, count: Int): Result<List<ActuationEvent>> = Result.success(events)
        override suspend fun acknowledgeEvents(upToOffset: Int): Result<Unit> = Result.success(Unit)
    }
}
