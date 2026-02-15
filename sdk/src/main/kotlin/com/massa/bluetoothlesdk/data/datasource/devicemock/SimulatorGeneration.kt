package com.massa.bluetoothlesdk.data.datasource.devicemock

/**
 * Interface to control the simulator's background generation.
 */
interface SimulatorGeneration {
    fun pauseSimulatorGeneration()
    fun resumeSimulatorGeneration()
}