# These rules will be automatically applied to any app that includes this SDK

# Keep the public API of the SDK
-keep public class com.massa.bluetoothlesdk.api.SyncManager {
    public *;
}

# Keep the Debug Event Manager for UI integration
-keep public class com.massa.bluetoothlesdk.data.datasource.devicemock.DebugEventManager {
    public *;
}

# Keep the data models as they are often serialized or used in UI
-keep public class com.massa.bluetoothlesdk.domain.model.** {
    public *;
}

# Keep data models used in the data layer
-keep class com.massa.bluetoothlesdk.data.model.** { *; }

# Ensure Hilt can still inject into the SDK classes even if the app is obfuscated
-keep class com.massa.bluetoothlesdk.di.** { *; }

# Keep attributes for reflection and debugging
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
