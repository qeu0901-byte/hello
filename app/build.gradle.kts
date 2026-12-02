plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.cart3r.dragonoffline"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.cart3r.dragonoffline"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"
    }
}
