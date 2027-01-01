-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class com.codeera.perkpulse.data.model.** {
    <fields>;
    <init>(...);
}
-keep,includedescriptorclasses class com.codeera.perkpulse.data.model.**$$serializer { *; }
