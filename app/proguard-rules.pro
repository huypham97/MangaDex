# [CẦN CHỐT: rules tối thiểu – chưa được kiểm chứng bằng release build thật]

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.waka.comic.**$$serializer { *; }
-keepclassmembers class com.waka.comic.** { *** Companion; }
-keepclasseswithmembers class com.waka.comic.** { kotlinx.serialization.KSerializer serializer(...); }

# Retrofit
-keepattributes Signature, Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Tink (protobuf-lite)
-keep class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite { *; }
