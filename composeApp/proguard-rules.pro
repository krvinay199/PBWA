# ============================================================
# PBWA — Android R8 / ProGuard Rules (Release Builds)
# ============================================================

# Preserve line numbers and source file names for readable crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin metadata & annotations used by Compose and kotlinx.serialization
-keepattributes *Annotation*,InnerClasses,Signature,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# ------------------------------------------------------------
# kotlinx.serialization
# Keep generated serializers, companion objects, and @Serializable models
# ------------------------------------------------------------
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.pbwa.app.domain.model.**$$serializer { *; }
-keep,includedescriptorclasses class com.pbwa.app.data.repository.**$$serializer { *; }
-keepclassmembers class com.pbwa.app.domain.model.** {
    *** Companion;
}
-keepclassmembers class com.pbwa.app.data.repository.** {
    *** Companion;
}
-keepclasseswithmembers class com.pbwa.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class com.pbwa.app.data.repository.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep enum names intact for JSON serialization / deserialization (valueOf / values)
-keepclassmembers enum com.pbwa.app.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep @Serializable fields from being stripped
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}

# ------------------------------------------------------------
# Kotlin Coroutines
# ------------------------------------------------------------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ------------------------------------------------------------
# Android WebView (in-app souvenir flipbook viewer)
# ------------------------------------------------------------
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# ------------------------------------------------------------
# Safe cleanup of unused debug logging in release builds (optional)
# ------------------------------------------------------------
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}

# Suppress benign warnings from Compose / Kotlin multiplatform metadata
-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn org.jetbrains.annotations.**
