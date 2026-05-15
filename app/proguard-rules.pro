# Keep data classes
-keep class com.antharjala.watch.data.model.** { *; }

# Keep DAO classes
-keep class com.antharjala.watch.data.db.** { *; }

# Keep repository classes
-keep class com.antharjala.watch.data.repository.** { *; }

# Keep service classes
-keep class com.antharjala.watch.domain.service.** { *; }

# Keep view models
-keep class com.antharjala.watch.ui.viewmodel.** { *; }

# Keep fragments
-keep class com.antharjala.watch.ui.fragment.** { *; }

# Keep activities
-keep class com.antharjala.watch.ui.activity.** { *; }

# Keep API interfaces
-keep class com.antharjala.watch.data.api.** { *; }

# Hilt configuration
-keepclasseswithmembernames class * {
    @dagger.hilt.* <methods>;
}

# Keep serializable classes
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }

# Gson
-keepclassmembers enum * { public static **[] values(); public static ** valueOf(java.lang.String); }
-keep class com.google.gson.stream.** { *; }
