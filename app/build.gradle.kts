plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
}

android {
    namespace = "com.upb.mercadopublicaciones"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.upb.mercadopublicaciones"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true // BuildConfig.DEBUG: el registro de peticiones solo se activa en debug
    }
}

// Room exporta el esquema de cada version a app/schemas: sirve para revisar las migraciones.
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Consumo de API REST: Retrofit + Gson + Corrutinas
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.kotlinx.coroutines.android)
    // Registro de las peticiones en Logcat (solo para depurar)
    implementation(libs.okhttp.logging.interceptor)
    // Imagenes de los productos
    implementation(libs.coil.compose)

    // Persistencia local: Room (la base de datos SQLite del telefono)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)  // soporte para Flow y suspend
    ksp(libs.androidx.room.compiler)        // genera el codigo (con ksp, no implementation)

    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver) // probar Retrofit sin internet
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
