# ==============================================================================
# NextAI Water Sort Magic — R8 / ProGuard Security & Optimization Rules
# Target API: 36 | Google Play Billing: 9.1.0 | 16 KB Page Size Compliant
# ==============================================================================

-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'com.nextai.global.watersort.internal'

# Keep Google Play Billing Library 9.1.0 classes & AIDL interfaces intact
-keep class com.android.vending.billing.** { *; }
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Keep NextAI Domain & Model data classes
-keep class com.nextai.global.watersort.model.** { *; }
-keep class com.nextai.global.watersort.billing.** { *; }
-keep class com.nextai.global.watersort.MainActivity { *; }

# Strip verbose/debug logs in release builds to prevent sensitive info leakage
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Keep Kotlin & Compose runtime annotations
-keepattributes *Annotation*,InnerClasses,EnclosingMethod,Signature
-dontwarn kotlinx.coroutines.**
