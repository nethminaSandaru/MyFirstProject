plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services) // ✅ Applies Firebase plugin correctly
}

android {
    namespace = "com.example.myapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.myapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // ✅ Firebase dependencies
    implementation("com.google.firebase:firebase-auth:22.3.0") // Firebase Auth
    implementation("com.google.firebase:firebase-firestore:26.0.0") // Firestore (if you're using it)
    implementation("androidx.cardview:cardview:1.0.0")
    implementation(libs.play.services.maps)
    implementation(libs.firebase.database)
    implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.27")
    testImplementation(libs.junit)
    implementation("de.hdodenhof:circleimageview:3.1.0")
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // Firebase Auth
    implementation("com.google.firebase:firebase-auth:22.3.0")
// Firebase Realtime Database
    implementation("com.google.firebase:firebase-database:20.3.0")
// Firebase Storage
    implementation("com.google.firebase:firebase-storage:20.3.0")
}
