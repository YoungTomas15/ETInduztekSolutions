// Misma configuración que el proyecto Sumativa 2 del curso.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // Procesador de anotaciones para Room
}

// ---------- Firma del APK (release) ----------
// Las claves NO se escriben aquí: se leen de keystore.properties (raíz del proyecto, fuera de Git).
// Si el archivo no existe, el build de release se genera sin firmar (debug siempre funciona).
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) keystorePropertiesFile.inputStream().use { load(it) }
}

android {
    namespace = "duoc.induzteksolutions"
    compileSdk = 36

    defaultConfig {
        applicationId = "duoc.induzteksolutions"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = rootProject.file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        // DEBUG: el que usa el botón Run de Android Studio. Se firma solo con la clave de depuración
        // (~/.android/debug.keystore), se puede depurar y convive con la versión release (".debug").
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isDebuggable = true
            // 10.0.2.2 = el PC visto desde el emulador (backend Spring Boot local)
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
        }
        // RELEASE: el que se entrega/publica. Firmado con NUESTRO .jks, no depurable.
        release {
            isDebuggable = false
            // R8 (minify) apagado: con Gson habría que agregar reglas para no renombrar los DTO.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // En un proyecto real aquí iría la URL https del servidor publicado.
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true // genera BuildConfig.BASE_URL y BuildConfig.DEBUG
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core + Lifecycle (MVVM)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Jetpack Compose
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.animation)

    // Navegación
    implementation(libs.androidx.navigation.compose)

    // Room (persistencia) + corrutinas
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)

    // CameraX (foto de evidencia del equipo revisado)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // Coil (mostrar fotos tomadas)
    implementation(libs.coil.compose)

    // Retrofit + Gson (backend propio Spring Boot y API externa de clima)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
