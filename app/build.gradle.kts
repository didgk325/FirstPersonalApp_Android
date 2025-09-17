plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    kotlin("plugin.serialization")
}

android {
    namespace = "com.example.firstpersonalapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.firstpersonalapp"
        minSdk = 27
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation("androidx.compose.material:material-icons-extended")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // 슈파베이스 설정
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.1")
    // 인터넷 이미지 가져오기
    implementation("com.github.bumptech.glide:compose:1.0.0-beta07")
    // view model
    val lifecycle_version = "2.5.1"
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")
    // ViewModel utilities for Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle_version")
    // Retrofit
    // com.회사명or개인이름.프로젝트명
    // 레트로핏
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // 컨버터?
    // 서버에서 들어온 제이슨 데이터를 -> 안드에서 사용하는 data class 로 만들어줌
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // ok http?
    // 통신 라이브러리
    implementation("com.squareup.okhttp3:okhttp:4.9.1")
    // 인터셉터
    // inter - between
    // cept - catch
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.1")
    // Navigation (화면 전환을 위해)
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Supabase
    implementation(platform("io.github.jan-tennert.supabase:bom:3.2.3"))
    implementation("io.github.jan-tennert.supabase:postgrest-kt")
    implementation("io.github.jan-tennert.supabase:auth-kt")
    implementation("io.github.jan-tennert.supabase:storage-kt")
    implementation("io.ktor:ktor-client-android:3.0.0-rc-1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}