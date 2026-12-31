plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    id("com.google.dagger.hilt.android")
    alias(libs.plugins.ksp)
}

// Real ads are opt-in so that testers never get them by accident.
// Production build only: ./gradlew bundleRelease -PrealAds=true
val realAds = providers.gradleProperty("realAds").orNull.toBoolean()

android {
    namespace = "com.example.findmylocation"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.mike.findmylocation"
        minSdk = 24
        targetSdk = 36
        versionCode = 8
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "USE_REAL_ADS", "false")
        }
        release {
            buildConfigField("boolean", "USE_REAL_ADS", "$realAds")
            isMinifyEnabled = true
            isShrinkResources = true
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    // AdMob
    implementation(libs.play.services.ads)
    // Icon
    implementation("androidx.compose.material:material-icons-extended:1.5.0")

    //viewmodel dependencies
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")  // For core ViewModel
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")  // For StateFlow integration
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")

    // Hilt
    ksp("com.google.dagger:hilt-android-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("com.google.dagger:hilt-android:2.51.1")

    implementation("androidx.core:core-splashscreen:1.0.1")
    // required for google play
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}