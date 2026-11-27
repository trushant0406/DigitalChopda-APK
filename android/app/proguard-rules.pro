# Preserve generic signatures and runtime annotations required by Retrofit & Gson under R8 fullMode
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Retrofit service interfaces & coroutines
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking interface com.digitalchopda.app.core.network.DigitalChopdaApiService

# Gson TypeTokens & @SerializedName DTO / domain models
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep,allowobfuscation class com.digitalchopda.app.core.network.** {
    <fields>;
    <init>(...);
}
-keep,allowobfuscation class com.digitalchopda.app.domain.model.LineItem {
    <fields>;
    <init>(...);
}

# Room Database, Entities, DAOs (constructors & fields kept for KSP _Impl)
-keep class * extends androidx.room.RoomDatabase
-keep,allowobfuscation class com.digitalchopda.app.data.local.database.*_Impl { *; }
-keepclassmembers class com.digitalchopda.app.data.local.entity.** {
    <fields>;
    <init>(...);
}

# WorkManager Worker reflection instantiation
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
