# FORGE R8 / ProGuard keep rules

# Keep kotlinx.serialization generated serializers and companions
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.example.forge.**$$serializer { *; }
-keepclassmembers class com.example.forge.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.forge.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep serializable enums and data models used in Room/JSON/GitHub Updater
-keepclassmembers enum com.example.forge.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.example.forge.domain.i18n.AppLanguage {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class com.example.forge.data.update.** { *; }
-keep class com.example.forge.data.local.ExerciseAssetCatalog$* { *; }
-keep class com.example.forge.data.local.entity.** { *; }
-keep class com.example.forge.data.preferences.UserPreferences { *; }
-keep class com.example.forge.domain.export.FullBackupPayload { *; }
-keep class com.example.forge.domain.export.ProgramSharePayload { *; }
-keep class com.example.forge.domain.math.PlateSpec { *; }
-keep class com.example.forge.worker.** { *; }
-keep class com.example.forge.widget.** { *; }
