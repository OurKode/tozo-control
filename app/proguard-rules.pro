# Optimization & R8 Shrinking Rules for TOZO Control

# Baseline Compose & AndroidX preservation
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep enum valueOf/values used for SharedPreferences restoration
-keepclassmembers enum com.ourkode.tozocontrol.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Strip debug/info/warn logs (including BLE hex payloads and MACs) in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
-keep class com.ourkode.tozocontrol.NavigationKeysKt { *; }

# Allow R8 full mode aggressive optimizations
-repackageclasses
-allowaccessmodification
