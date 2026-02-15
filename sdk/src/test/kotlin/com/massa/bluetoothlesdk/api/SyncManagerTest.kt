package com.massa.bluetoothlesdk.api

import com.massa.bluetoothlesdk.domain.model.*
import com.massa.bluetoothlesdk.domain.usecase.SyncDataUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import java.time.Instant

class SyncManagerTest {

    private lateinit var mockSyncUseCase: SyncDataUseCase
    private lateinit var syncManager: SyncManager
    private val config = SyncConfig()

    @Before
    fun setup() {
        mockSyncUseCase = mock(SyncDataUseCase::class.java)
        // Mock the status flow
        `when`(mockSyncUseCase.status).thenReturn(MutableStateFlow(SyncStatus.Idle))
        syncManager = SyncManager(mockSyncUseCase, config)
    }

    @Test
    fun `sync returns success when usecase succeeds`() = runTest {
        // Given
        val events = listOf(ActuationEvent("1", Instant.now(), "dev", 1))
        `when`(mockSyncUseCase.execute()).thenReturn(Result.success(events))

        // When
        val result = syncManager.sync()

        // Then
        assertTrue(result.isSuccess)
        assertEquals(events, result.getOrNull())
    }

    @Test
    fun `sync returns failure when connection fails`() = runTest {
        // Given
        val exception = Exception("Connection failed")
        `when`(mockSyncUseCase.execute()).thenReturn(Result.failure(exception))

        // When
        val result = syncManager.sync()

        // Then
        assertTrue(result.isFailure)
        assertEquals("Connection failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `sync returns failure when sync fails`() = runTest {
        // Given
        val exception = Exception("Sync failed")
        `when`(mockSyncUseCase.execute()).thenReturn(Result.failure(exception))

        // When
        val result = syncManager.sync()

        // Then
        assertTrue(result.isFailure)
        assertEquals("Sync failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `sync returns failure on timeout`() = runTest {
        // Given
        val exception = Exception("Timeout")
        `when`(mockSyncUseCase.execute()).thenReturn(Result.failure(exception))

        // When
        val result = syncManager.sync()

        // Then
        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }
}
