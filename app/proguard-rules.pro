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

# Unity Ads SDK (reflection & JavaScript bridge safety under R8)
-keepattributes SourceFile,LineNumberTable
-keepattributes JavascriptInterface
-keepclassmembers class com.unity3d.ads.** { *; }
-keepclassmembers class com.unity3d.services.** { *; }
-dontwarn com.unity3d.**
-dontwarn com.google.ads.**

