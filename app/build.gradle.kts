import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        load(file.inputStream())
    }
}
val tmdbApiKey = localProperties.getProperty("TMDB_API_KEY") ?: ""

android {
    namespace = "com.fara.movies"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.fara.movies"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "TMDB_API_KEY", "\"$tmdbApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
                buildConfigField("String", "BASE_URL", "\"https://api.themoviedb.org/3/\"")
                buildConfigField("String", "IMAGE_URL", "\"https://image.tmdb.org/t/p/w500/\"")
            }
        }
        debug {
            buildConfigField("String", "BASE_URL", "\"https://api.themoviedb.org/3/\"")
            buildConfigField("String", "IMAGE_URL", "\"https://image.tmdb.org/t/p/w500/\"")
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
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    with(libs) {
        // Core & Compose
        implementation(platform(androidx.compose.bom))
        implementation(androidx.compose.foundation)
        implementation(androidx.core.ktx)
        implementation(androidx.lifecycle.runtime.ktx)
        implementation(androidx.lifecycle.runtime.compose)
        implementation(androidx.lifecycle.viewmodel.compose)
        implementation(androidx.activity.compose)
        implementation(androidx.compose.material3)
        implementation(androidx.compose.ui)
        implementation(androidx.compose.ui.graphics)
        implementation(androidx.compose.ui.tooling.preview)

        // Navigation & Hilt & Serialization
        implementation(androidx.navigation.compose)
        implementation(androidx.hilt.navigation.compose)
        implementation(kotlinx.serialization.json)
        implementation(hilt.android)
        ksp(hilt.compiler)

        // Networking & Moshi
        implementation(retrofit.core)
        implementation(retrofit.converter.moshi)
        implementation(okhttp.core)
        implementation(okhttp.logging)
        implementation(moshi.kotlin)
        ksp(moshi.codegen)

        // Chucker
        debugImplementation(chucker.debug)
        releaseImplementation(chucker.release)

        // Paging 3, Coil & YouTube Player
        implementation(androidx.paging.runtime)
        implementation(androidx.paging.compose)
        implementation(coil.compose)
        implementation(youtube.player)

        // Icons
        implementation(androidx.compose.material.icons.core)
        implementation(androidx.compose.material.icons.extended)

        // Unit Testing (src/test)
        testImplementation(libs.junit)
        testImplementation(libs.kotlinx.coroutines.test)
        testImplementation(libs.mockk)
        testImplementation(libs.androidx.paging.testing)
        testImplementation(libs.androidx.paging.common)

        // Android UI Testing (src/androidTest)
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(libs.androidx.compose.ui.test.junit4)
        debugImplementation(libs.androidx.compose.ui.tooling)
        debugImplementation(libs.androidx.compose.ui.test.manifest)
    }
}