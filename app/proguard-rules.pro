# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /sdk/tools/proguard/proguard-android.txt

# Keep Compressor
-keep class id.zelory.compressor.** { *; }

# Media3 Transformer
-keep class androidx.media3.** { *; }
