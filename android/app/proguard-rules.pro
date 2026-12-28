# Preserve generic signatures and runtime annotations under R8 fullMode
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Preserve kotlinx.serialization DTOs & generated serializers in :shared under R8 fullMode
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keep,includedescriptorclasses class com.digitalchopda.shared.network.**$$serializer { *; }
-keepclassmembers class com.digitalchopda.shared.network.** {
    *** Companion;
}
-keepclasseswithmembers class com.digitalchopda.shared.network.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.digitalchopda.shared.network.** {
    <fields>;
    <init>(...);
}

# Preserve serialized domain model LineItem (stored inside Room JSON columns) under R8 fullMode
-keep,includedescriptorclasses class com.digitalchopda.shared.domain.model.LineItem$$serializer { *; }
-keepclassmembers class com.digitalchopda.shared.domain.model.LineItem {
    *** Companion;
}
-keepclasseswithmembers class com.digitalchopda.shared.domain.model.LineItem {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.digitalchopda.shared.domain.model.LineItem {
    <fields>;
    <init>(...);
}

# Room Multiplatform Database, Entities, DAOs (constructors & fields kept for KSP _Impl)
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabaseConstructor
-keep,allowobfuscation class com.digitalchopda.shared.data.local.database.*_Impl { *; }
-keepclassmembers class com.digitalchopda.shared.data.local.entity.** {
    <fields>;
    <init>(...);
}
-keep class androidx.sqlite.driver.bundled.** { *; }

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
