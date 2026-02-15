package com.massa.bluetoothlesdk.di

import com.massa.bluetoothlesdk.data.datasource.HailieSensor
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorGeneration
import com.massa.bluetoothlesdk.data.datasource.devicemock.HailieSensorImpl
import com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorConfig
import com.massa.bluetoothlesdk.data.repository.SensorRepositoryImpl
import com.massa.bluetoothlesdk.domain.model.SyncConfig
import com.massa.bluetoothlesdk.domain.repository.SensorRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SDKModule {

    @Binds
    @Singleton
    abstract fun bindSensorRepository(
        sensorRepositoryImpl: SensorRepositoryImpl
    ): SensorRepository

    @Binds
    @Singleton
    abstract fun bindHailieSensor(
        hailieSensorImpl: HailieSensorImpl
    ): HailieSensor

    @Binds
    @Singleton
    abstract fun bindSimulatorGeneration(
        impl: HailieSensorImpl
    ): SimulatorGeneration

    companion object {
        @Provides
        @Singleton
        fun provideDefaultSyncConfig(): SyncConfig {
            return SyncConfig()
        }

        @Provides
        @Singleton
        fun provideSimulatorConfig(): SimulatorConfig {
            return SimulatorConfig()
        }
    }
}
