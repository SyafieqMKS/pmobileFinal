plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.TugasAkhir.pmobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.TugasAkhir.pmobile"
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

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    // ========================
    // ANDROID CORE
    // ========================
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ========================
    // FIREBASE (PAKAI BOM)
    // ========================
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    // Firestore (jadwal & tugas)
    implementation("com.google.firebase:firebase-firestore-ktx")

    // Firebase Authentication (LOGIN & REGISTER)
    implementation("com.google.firebase:firebase-auth-ktx")

    // Firebase Storage (UPLOAD FOTO PROFIL) ← TAMBAHKAN INI
    implementation("com.google.firebase:firebase-storage-ktx")

    // ========================
    // IMAGE LOADING (GLIDE)
    // ========================
    implementation("com.github.bumptech.glide:glide:4.16.0")  // ← TAMBAHKAN INI

    // ========================
    // TESTING
    // ========================
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}