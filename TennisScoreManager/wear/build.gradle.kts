// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

// TSM sull'orologio (Wear OS): l'orologio fa da braccialetto e da telecomando. Annuncia via Bluetooth lo stesso
// servizio dei braccialetti TSM, così il telefono lo collega come gli altri: due tasti danno il punto all'uno o
// all'altro, uno scorrimento annulla, il punteggio arriva sul polso. Niente Google Play Services (per F-Droid): solo il
// Bluetooth di Android e le librerie AndroidX per lo schermo a riposo e la scorciatoia (tile).
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.tennis.scoremanager.wear"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.steve_linux.tsm.wear"
        // Wear OS 3 (Android 11) e successivi.
        minSdk = 30
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isReturnDefaultValues = true }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(libs.androidx.activity)
    // Schermo a riposo (AmbientLifecycleObserver): resta nell'app col polso giù.
    implementation(libs.wear)
    // La scorciatoia scorrendo dal quadrante.
    implementation(libs.wear.tiles)
    implementation(libs.wear.protolayout)
    implementation(libs.concurrent.futures)
    // Il punteggio dentro il quadrante (complicazione).
    implementation(libs.wear.complications)
    testImplementation(libs.junit)
}
