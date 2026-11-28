// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

// TSM sull'orologio (Wear OS): l'orologio fa da braccialetto. Annuncia via Bluetooth lo stesso servizio dei
// braccialetti TSM, così il telefono lo collega come gli altri: un tocco dà il punto, il punteggio arriva sul polso.
// Niente Google Play Services (per F-Droid): solo il Bluetooth di Android.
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
        versionCode = 1
        versionName = "1.0"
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
    testImplementation(libs.junit)
}
