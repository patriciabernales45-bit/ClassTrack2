    plugins {
        alias(libs.plugins.android.application)
        alias(libs.plugins.compose.compiler)
    }

    android {
        packaging {
            jniLibs {
                useLegacyPackaging = true
            }
        }
        namespace = "com.example.classtrack"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        buildFeatures {
            compose = true
        }

        defaultConfig {
            applicationId = "com.example.classtrack"
            minSdk = 24
            targetSdk = 36
            versionCode = 1
            versionName = "1.0"

            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        buildTypes {
            release {
                optimization {
                    enable = false
                }
            }
        }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }
    }

    dependencies {
        implementation(libs.androidx.activity.ktx)
        implementation(libs.androidx.appcompat)
        implementation(libs.androidx.constraintlayout)
        implementation(libs.androidx.core.ktx)
        implementation(libs.material)
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(libs.androidx.junit)
        // Jetpack Compose
        implementation(platform("androidx.compose:compose-bom:2026.11.01"))

        implementation("androidx.compose.ui:ui")
        implementation("androidx.compose.ui:ui-graphics")
        implementation("androidx.compose.ui:ui-tooling-preview")
        implementation("androidx.compose.foundation:foundation")
        implementation("androidx.compose.material3:material3")
        implementation("androidx.compose.runtime:runtime")

        implementation("androidx.activity:activity-compose:1.13.0")

        debugImplementation("androidx.compose.ui:ui-tooling")
        // screens + navigation + ViewModel
        implementation("androidx.navigation:navigation-compose:2.8.4")
        implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
        // talking to the PHP/MySQL server
        implementation("com.squareup.okhttp3:okhttp:4.12.0")
        implementation("com.google.code.gson:gson:2.11.0")
        // reading the COR photo + camera document scanner
        // ML Kit OCR - updated bundled text recognition
        implementation("com.google.mlkit:text-recognition:16.0.1")

    // Google ML Kit Document Scanner - keep scanning feature
        implementation("com.google.android.gms:play-services-mlkit-document-scanner:16.0.0")
        implementation("androidx.compose.material:material-icons-extended")
    }