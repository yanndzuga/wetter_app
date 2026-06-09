plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.wetter_app"

    // CRITICAL STABILITY FIX: Reverted experimental API 36 to standard stable API 34
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.wetter_app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Kotlin DSL syntax for minify
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        // CRITICAL ARCHITECTURE FIX: Miro board explicitly demands JDK-17
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Default dependencies from your Version Catalog (libs.versions.toml)
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    // --- ADDED FOR FLOSS WEATHER APP ARCHITECTURE ---

    // Retrofit & Gson for API calls and JSON parsing
    // Using explicit string literals because they are not yet in your libs.versions.toml
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Android Architecture Components (ViewModel & LiveData)
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.6.2")
    implementation("androidx.lifecycle:lifecycle-livedata:2.6.2")
}