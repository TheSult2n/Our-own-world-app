# Keep Firestore model classes for reflection deserialization
-keepclassmembers class com.alamnalkhas.app.data.model.** { *; }
-keepattributes *Annotation*, Signature
-dontwarn com.google.firebase.**
