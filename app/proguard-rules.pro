# Keep kotlinx.serialization generated serializers and Companion objects
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.tajikmarket.tojikmorket.**$$serializer { *; }
-keepclassmembers class com.tajikmarket.tojikmorket.** {
    *** Companion;
}
-keepclasseswithmembers class com.tajikmarket.tojikmorket.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Retrofit service interfaces
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep interface com.tajikmarket.tojikmorket.core.network.api.** { *; }

# Keep generated Protobuf lite messages
-keep class com.tajikmarket.tojikmorket.core.datastore.proto.** extends com.google.protobuf.GeneratedMessageLite {
    <fields>;
    <methods>;
}

# Strip verbose, debug, and info logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
