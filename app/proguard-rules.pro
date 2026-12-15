# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Preserve WebView @JavascriptInterface bridge methods in minified release APKs
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class com.example.ui.components.** {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class com.example.ui.screens.mosque.** {
    @android.webkit.JavascriptInterface <methods>;
}

# Preserve kotlinx.serialization serializers & Room generated implementations
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.media3.**
-dontwarn kotlinx.serialization.**

# Preserve stack trace line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
