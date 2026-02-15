# Keep all Compose-related classes
-keep class androidx.compose.** { *; }
-keep interface androidx.compose.** { *; }

# Keep Hilt-related classes
-keep class dagger.hilt.** { *; }
-keep interface dagger.hilt.** { *; }

# Keep the SDK API
-keep class com.massa.bluetoothlesdk.** { *; }

# Keep ViewModel classes
-keep class androidx.lifecycle.ViewModel { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep Kotlin metadata
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes SourceFile,LineNumberTable

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
