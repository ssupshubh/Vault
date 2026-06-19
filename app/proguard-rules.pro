# Keep Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-keep,allowdictionaryobfuscation class kotlinx.serialization.** { *; }
-keepclassmembers class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }

# Keep Room Database Entities and DAOs
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep @androidx.room.Database class * { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * implements androidx.room.RoomDatabase { *; }

# Keep Provider Service for OS manifest instantiation
-keep class com.example.mycredman.MyCredentialProviderService { *; }