# Project Architecture

This document describes the architectural patterns and technical decisions made in the Bluetooth LE SDK project.

## Architectural Pattern: Clean Architecture

The project follows **Clean Architecture** to ensure separation of concerns, testability, and independence from external frameworks.

### 1. API Layer (External Interface)
*   **`SyncManager`**: The main entry point for the application. It exposes a simple `sync()` method and a `status` Flow.
*   **`DebugEventManager`**: A singleton that collects internal events from both the SDK and the Simulator to be displayed in the UI.

### 2. Domain Layer (Business Logic)
*   **Use Cases**: `SyncDataUseCase` encapsulates the orchestration of the synchronization flow (Bonding -> Connection -> Fetch -> Acknowledge -> Disconnect).
*   **Models**: Pure Kotlin data classes representing `ActuationEvent`, `SyncStatus`, and `SyncConfig`.
*   **Repository Interfaces**: Defines the contract for data operations, keeping the domain layer unaware of the data source implementation.

### 3. Data Layer (Implementation)
*   **`SensorRepositoryImpl`**: Implements the domain repository, coordinating data flow from the BLE data source.
*   **`HailieSensor`**: Interface for Bluetooth operations.
*   **`devicemock` (Simulator)**: A sophisticated implementation of `HailieSensor` that simulates a physical Hailie device.
    *   **`HailieSensorSimulator`**: Manages the simulated device state, BLE state machine, and event generation.
    *   **`HailieSensorEventGenerator`**: Produces realistic historical and real-time actuation data.

## Data Synchronization Protocol

The SDK uses a **Chunk-based Acknowledgment** protocol:
1.  **Fetch**: SDK requests `N` events starting from offset 0.
2.  **Process**: SDK stores/processes the received events.
3.  **Acknowledge**: SDK sends an acknowledgment for `N` events.
4.  **Clear**: The device (simulator) removes the acknowledged events from its pending queue.
5.  **Repeat**: The process repeats until the device reports 0 pending events.

## Dependency Injection

The project uses **Hilt (Dagger)** for dependency injection:
*   **`SDKModule`**: Configures bindings for repositories and data sources.
*   **`DeviceSimulatorModule`**: Provides the singleton instances for the simulator and its configuration.

## Testing Strategy

*   **Unit Tests**: Located in `sdk/src/test`, covering Use Cases and Repositories using Mock implementations.
*   **Simulator-based Testing**: The `test-app` serves as an integration testing environment where manual failure modes can be triggered to verify SDK resilience.

## UI Layer (Test App)

*   Built with **Jetpack Compose**.
*   Follows **MVVM** pattern with `SyncViewModel` managing the UI state and observing flows from the SDK.
*   Features a non-intrusive debug log that supports manual inspection without forced auto-scrolling when reading history.
