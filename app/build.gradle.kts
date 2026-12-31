plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val releaseStoreFile = providers.environmentVariable("RIDER_KEYSTORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("RIDER_KEYSTORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("RIDER_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("RIDER_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword)
    .all { !it.isNullOrBlank() }

android {
    namespace = "com.rider.watermanager"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rider.watermanager"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "FIREBASE_API_KEY", "\"\${providers.gradleProperty("RIDER_FIREBASE_API_KEY").orElse(providers.environmentVariable("RIDER_FIREBASE_API_KEY").orElse(""))}\"")
        buildConfigField("String", "FIREBASE_APP_ID", "\"\${providers.gradleProperty("RIDER_FIREBASE_APP_ID").orElse(providers.environmentVariable("RIDER_FIREBASE_APP_ID").orElse(""))}\"")
        buildConfigField("String", "FIREBASE_PROJECT_ID", "\"\${providers.gradleProperty("RIDER_FIREBASE_PROJECT_ID").orElse(providers.environmentVariable("RIDER_FIREBASE_PROJECT_ID").orElse(""))}\"")
        buildConfigField("String", "FIREBASE_SENDER_ID", "\"\${providers.gradleProperty("RIDER_FIREBASE_SENDER_ID").orElse(providers.environmentVariable("RIDER_FIREBASE_SENDER_ID").orElse(""))}\"")
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storeType = providers.environmentVariable("RIDER_KEYSTORE_TYPE").orElse("JKS").get()
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    implementation("androidx.room:room-runtime:2.7.0")
    implementation("androidx.room:room-ktx:2.7.0")
    ksp("androidx.room:room-compiler:2.7.0")

    implementation(platform("com.google.firebase:firebase-bom:33.10.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-messaging")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
