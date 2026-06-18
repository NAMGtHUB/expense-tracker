# Hilt
-keep,allowobfuscation,allowshrinking class dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep class com.nj2407.expensetracker.MainApplication { *; }
-keep @dagger.hilt.android.HiltAndroidApp class *
-keep @dagger.hilt.android.lifecycle.HiltViewModel class *

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keepattributes Signature, *Annotation*

# Room
-keep class * extends androidx.room.RoomDatabase
-keep class androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class *
-keep class com.nj2407.expensetracker.data.local.entity.** { *; }

# Retrofit + Gson
-keepattributes Signature, EnclosingMethod, InnerClasses
-keep class retrofit2.** { *; }
-keep class com.google.gson.** { *; }
-keep class com.nj2407.expensetracker.data.remote.api.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Coroutines
-keepnames class kotlinx.coroutines.** { *; }

# Domain Models
-keep class com.nj2407.expensetracker.domain.model.** { *; }
