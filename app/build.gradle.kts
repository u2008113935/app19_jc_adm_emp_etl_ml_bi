plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.app19_jc_adm_emp_etl_ml_bi"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.app19_jc_adm_emp_etl_ml_bi"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URL de la API Delicia (10.0.2.2 = tu PC vista desde el emulador)
        // buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/\"")
        //buildConfigField("String", "BASE_URL", "\"http://192.168.1.50:8000/\"")
        //buildConfigField("String", "BASE_URL", "\"http://127.0.0.1:8000/\"")
        buildConfigField("String", name = "BASE_URL", value = "\"https://api-delicia-node.onrender.com/\"" )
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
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

    // VIEWMODEL
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // VIEW: navegación
    implementation(libs.androidx.navigation.compose)

    // MODEL / local
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    // MODEL / remote
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // MODEL: sincronización offline
    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)   // íconos de la barra inferior
    implementation(libs.zxing.core)                             // dibuja el QR de Banco Andino

    implementation(libs.coil.compose)                           // muestra las fotos de los productos

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}