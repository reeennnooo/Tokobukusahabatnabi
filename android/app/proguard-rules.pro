# Keep Kotlinx Serialization models & generated serializers under R8
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class id.sahabatnabi.tokobuku.data.** { *; }
-keep,includedescriptorclasses class id.sahabatnabi.tokobuku.data.**$$serializer { *; }
-keepclassmembers class id.sahabatnabi.tokobuku.data.** {
    *** Companion;
}
-keepclasseswithmembers class id.sahabatnabi.tokobuku.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
