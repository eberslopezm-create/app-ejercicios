plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Cada compilación en GitHub sube el número de versión, para que el teléfono acepte la actualización.
val numero = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

android {
    namespace = "gt.fuerzavital.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "gt.fuerzavital.app"
        minSdk = 26
        targetSdk = 34
        versionCode = numero
        versionName = "0.1.$numero"
    }

    // Firma fija: así cada APK nuevo se instala encima del anterior sin borrar nada.
    signingConfigs {
        create("propia") {
            storeFile = file("fuerzavital.jks")
            storePassword = "fuerzavital"
            keyAlias = "fuerzavital"
            keyPassword = "fuerzavital"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("propia")
        }
        debug {
            signingConfig = signingConfigs.getByName("propia")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.media:media:1.7.0")
}
