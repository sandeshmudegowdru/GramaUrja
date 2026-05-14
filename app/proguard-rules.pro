# Grama-Urja — keep Firebase / Gson models if you add serialization later
-keepattributes Signature
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
}
