# Calcora ProGuard Rules

# --- General Android & Kotlin ---
-keepattributes SourceFile,LineNumberTable,Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
-dontwarn kotlinx.**

# --- Jetpack Compose ---
# Compose UI usually doesn't need specific rules if using R8, 
# but these are safe defaults for custom components.
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.material3.** { *; }
-keep class com.maheswara660.calcora.ui.** { *; }

# --- Custom Math Engine ---
# Keep the math engine logic to avoid issues with BigDecimal precision and reflection
-keep class com.maheswara660.calcora.engine.** { *; }
-keep class com.maheswara660.calcora.calculator.** { *; }

# --- Database ---
# Keep the DBHelper and data models
-keep class com.maheswara660.calcora.history.** { *; }

# --- Config & Settings ---
-keep class com.maheswara660.calcora.settings.** { *; }

# --- System & Support ---
-dontwarn androidx.core.view.WindowInsetsControllerCompat
-dontwarn android.view.WindowInsetsController

# Keep entry points
-keep class com.maheswara660.calcora.MainActivity { *; }