plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.example.inkpiki"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.inkpiki"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        // Móvil por USB o emulador: ejecutar antes "adb reverse tcp:3000 tcp:3000"
        //buildConfigField("String", "BASE_URL", "\"https://ink-pixi-backend.vercel.app/api\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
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

// Alinea el stdlib de Kotlin con el compilador (2.2.10): algunas librerías transitivas piden 2.5.0
configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:2.2.10", "org.jetbrains.kotlin:kotlin-stdlib-common:2.2.10")
    }
}

dependencies {
    // Idiomas por aplicación: persistencia compatible desde Android 8.
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.graphics)

    //Serializable y navigation
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    //iconos
    implementation("androidx.compose.material:material-icons-extended")
    //Hilt
    implementation("com.google.dagger:hilt-android:2.60.1")
    ksp("com.google.dagger:hilt-android-compiler:2.60.1")
    // Room: caché local de categorías
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")
    // Retrofit y Gson
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    // Coil para cargar las imágenes de las obras desde una URL
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
    // Hilt Navigation Compose (para usar hiltViewModel() en las pantallas)
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    // Añade esta línea junto a tus otras dependencias de Compose:
    implementation("androidx.compose.runtime:runtime")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}