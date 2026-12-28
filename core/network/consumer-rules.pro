# Keep kotlinx.serialization generated serializers and Companion objects
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.tajikmarket.tojikmorket.core.network.**$$serializer { *; }
-keepclassmembers class com.tajikmarket.tojikmorket.core.network.** {
    *** Companion;
}
-keepclasseswithmembers class com.tajikmarket.tojikmorket.core.network.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Retrofit service interfaces and method signatures
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep interface com.tajikmarket.tojikmorket.core.network.api.** { *; }
