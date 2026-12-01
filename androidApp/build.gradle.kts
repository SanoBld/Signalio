import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

val ksProps =
    Properties().apply {
        rootProject
            .file("keystore.properties")
            .takeIf { it.exists() }
            ?.inputStream()
            ?.use(::load)
    }

android {
    namespace = "app.signalio"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "app.signalio"
        minSdk = 26
        targetSdk = 37
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName =
            providers
                .gradleProperty("appVersion")
                .get()
                .trim()
                .removePrefix("v")
                .ifBlank { "0.0.0" }
    }
    signingConfigs {
        getByName("debug") {
            // Fixed key so every CI build can update the previous one without uninstalling.
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            storeFile = file(ksProps.getProperty("storeFile", "release.jks"))
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ksProps.getProperty("storePassword")
            keyAlias = System.getenv("KEY_ALIAS") ?: ksProps.getProperty("keyAlias")
            keyPassword = System.getenv("KEY_PASSWORD") ?: ksProps.getProperty("keyPassword")
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (file("release.jks").exists()) signingConfig = signingConfigs.getByName("release")
        }
    }
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
            isUniversalApk = true
        }
    }
    compileOptions { isCoreLibraryDesugaringEnabled = true }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.koin.android)
    implementation(libs.timber)
    coreLibraryDesugaring(libs.desugaring)
}
