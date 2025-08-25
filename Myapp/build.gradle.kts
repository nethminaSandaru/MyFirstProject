plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.gms.google.services) apply false
}

buildscript {
    repositories {
        google()
        mavenCentral()
    }

    dependencies {
        // ✅ Keep this line for Firebase plugin
        classpath("com.google.gms:google-services:4.4.3")
    }
}
