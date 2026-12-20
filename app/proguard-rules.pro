-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.archstudio.free.domain.model.**$$serializer { *; }
-keepclassmembers class com.archstudio.free.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.archstudio.free.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
