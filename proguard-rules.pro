# Mantém classes do Leanback
-keep class androidx.leanback.** { *; }
-dontwarn androidx.leanback.**

# Mantém modelo de dados
-keep class com.tvapp.lite.model.** { *; }

# Coil
-dontwarn coil.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

# WebView JavaScript interface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
