# DemoBank — keep rules for Retrofit / Gson models if minify is enabled later
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# Gson-mapped API models (reflection)
-keep class com.demobank.app.data.model.** { *; }
# Retrofit service interfaces
-keep,allowobfuscation interface com.demobank.app.data.api.** { *; }
# CameraX / ML Kit ship consumer rules; keep stack traces readable in BrowserStack logs
-keepattributes SourceFile,LineNumberTable

# BrowserStack instruments these SDKs at upload time (camera image/video injection,
# biometric injection, network logs). Keep names intact so its hooks still match.
-keep class androidx.camera.** { *; }
-keep class androidx.biometric.** { *; }
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
