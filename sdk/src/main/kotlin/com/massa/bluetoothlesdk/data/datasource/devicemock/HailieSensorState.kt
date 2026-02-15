package com.massa.bluetoothlesdk.data.datasource.devicemock

import com.massa.bluetoothlesdk.data.model.BondState
import com.massa.bluetoothlesdk.data.model.ConnectionState
import com.massa.bluetoothlesdk.domain.model.ActuationEvent

/**
 * Defines the behavior modes for the simulator.
 */
enum class SimulatorBehavior {
    NORMAL,
    BONDING_FAILURE,
    CONNECTION_FAILURE,
    SYNC_FAILURE,
    TIMEOUT,
    SYNC_TIMEOUT
}

/**
 * Represents the complete state of the simulated Hailie device.
 * This is the "server side" (the physical sensor).
 */
data class SimulatedDeviceState(
    val bondState: BondState = BondState.NONE,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val isBonded: Boolean = false,
    val isConnected: Boolean = false,
    val pendingEvents: List<SimulatedActuationEvent> = emptyList(),
    val acknowledgedEventCount: Int = 0,
    val lastSyncTime: Long = 0L,
    val isFailureMode: Boolean = false,
    val failureReason: String? = null
)

/**
 * Simulator configuration to control device behavior.
 */
data class SimulatorConfig(
    // Behavior mode
    var behavior: SimulatorBehavior = SimulatorBehavior.NORMAL,

    // Timeouts and delays
    val bondingDelayMs: Long = 2000,
    val connectionDelayMs: Long = 1500,
    val disconnectionDelayMs: Long = 500,
    val eventReadDelayMs: Long = 100,
    val acknowledgeDelayMs: Long = 200,
    
    // Event configuration
    val maxEventsPerSync: Int = 100,
    val eventGenerationIntervalMs: Long = 5000,
    val generateEventsAutomatically: Boolean = true
)

/**
 * Represents an actuation event in the simulator context.
 * Includes metadata about the event state.
 */
data class SimulatedActuationEvent(
    val event: ActuationEvent,
    val isAcknowledged: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)
