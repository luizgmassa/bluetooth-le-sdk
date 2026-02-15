# Bluetooth LE SDK & Test App

This project consists of a professional Android SDK for interacting with Hailie devices via Bluetooth Low Energy (BLE), along with a comprehensive Test Application that includes an embedded device simulator.

## Project Structure

The project is organized into two main modules:

1.  **`sdk/`**: The core library containing the BLE logic, domain models, and data sources.
    *   Includes an **Embedded Simulator** (`devicemock`) for testing without physical hardware.
    *   Uses **Clean Architecture** principles (Data, Domain, API layers).
    *   Features a `DebugEventManager` for real-time internal tracking.
2.  **`test-app/`**: A Jetpack Compose application to demonstrate and test the SDK features.
    *   Provides a UI to configure SDK parameters.
    *   Includes a control panel for the device simulator behavior.
    *   Displays a real-time debug event log.

## Key Features

*   **Robust Synchronization**: Handles bonding, connection, and data transfer with automatic retries and backoff logic.
*   **Manual Simulator Control**: Test various edge cases by manually selecting simulator behaviors (Normal, Failures, Timeouts).
*   **Real-time Debugging**: Observe internal SDK and Simulator actions through a dedicated event log in the UI.
*   **Clean Architecture**: Highly testable and maintainable code structure using Hilt for Dependency Injection.

## Getting Started

### Prerequisites
*   Android Studio Ladybug or newer.
*   JDK 17+.
*   Android SDK 24+ (Android 7.0).

### Running the Project
1.  Clone the repository.
2.  Open the project in Android Studio.
3.  Build and run the `test-app` module on an emulator or physical device.
4.  Use the **Simulator Behavior** dropdown to select a test scenario.
5.  Click **Start Sync** to begin the synchronization process.

## Configuration

The SDK can be configured via `SyncConfig`:
*   `maxRetries`: Number of attempts for bonding/connection.
*   `chunkSize`: Number of events to fetch per request.
*   `timeouts`: Customizable timeouts for bonding, connection, and sync.

## License
This project is proprietary and intended for internal use.
