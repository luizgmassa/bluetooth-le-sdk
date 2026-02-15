# --- SDK Public API Protection ---
# Keep the public facade and its public methods
-keep public class com.massa.bluetoothlesdk.api.SyncManager {
    public *;
}

# Keep the Debug Event Manager for UI integration
-keep public class com.massa.bluetoothlesdk.data.datasource.devicemock.DebugEventManager {
    public *;
}

# Keep the new interfaces
-keep public interface com.massa.bluetoothlesdk.data.datasource.HailieSensor { *; }
-keep public interface com.massa.bluetoothlesdk.data.model.GattConnection { *; }
-keep public interface com.massa.bluetoothlesdk.data.datasource.devicemock.SimulatorGeneration { *; }

# Keep all public models in the domain package
-keep public class com.massa.bluetoothlesdk.domain.model.** {
    public *;
}

# Keep data models used in the data layer
-keep class com.massa.bluetoothlesdk.data.model.** { *; }

# --- Hilt / Dagger Specific Rules ---
# Hilt uses reflection and generates classes that must be preserved
-keep class dagger.hilt.** { *; }
-keep class com.massa.bluetoothlesdk.di.** { *; }
-keep @dagger.hilt.EntryPoint class *
-keep @dagger.Module class *

# --- Kotlin Coroutines & Flow ---
# Prevent obfuscation of coroutine internal names
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# --- Simulator (Mock) ---
# Keep simulator classes as they are currently embedded in the SDK for testing
-keep class com.massa.bluetoothlesdk.data.datasource.devicemock.** { *; }

# --- General Library Rules ---
# Allow optimization but keep attributes for debugging and reflection
-keepattributes Exceptions, InnerClasses, Signature, Deprecated, SourceFile, LineNumberTable, *Annotation*, EnclosingMethod

# Keep internal classes but allow obfuscation (unless they are injected by Hilt)
-keep,allowobfuscation class com.massa.bluetoothlesdk.**

# Suppress warnings from common libraries
-dontwarn javax.annotation.**
-dontwarn javax.inject.**
