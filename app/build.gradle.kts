plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // kotlin Annotation
    id ("org.jetbrains.kotlin.kapt")
    //kapt --> ksp
    id ("com.google.devtools.ksp")

    id("com.google.gms.google-services")
}

android {
    namespace = "com.ssafy.ssafyfinalproject"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ssafy.ssafyfinalproject"
        minSdk = 24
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
    kotlinOptions {
        jvmTarget = "11"
    }

    viewBinding {
        enable = true
    }
    //DataBinding
    dataBinding{
        enable = true
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.room.common.jvm)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.viewbinding)
    // implementation(libs.googleid)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // OkHttp Logging (디버깅용)
    implementation("com.squareup.okhttp3:logging-interceptor:4.10.0")

    // 레트로핏
    // https://github.com/square/retrofit
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")
    // https://github.com/square/retrofit/tree/master/retrofit-converters/gson
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")

    // https://github.com/square/okhttp
    implementation ("com.squareup.okhttp3:okhttp:4.9.0")
    // https://github.com/square/okhttp/tree/master/okhttp-logging-interceptor
    implementation ("com.squareup.okhttp3:logging-interceptor:4.9.0")

    implementation ("androidx.fragment:fragment-ktx:1.8.6")

    //Splash Screen
    implementation ("androidx.core:core-splashscreen:1.0.1")

    // https://github.com/ybq/Android-SpinKit
    implementation ("com.github.ybq:Android-SpinKit:1.4.0")
    
    //Room 의존성 추가
    implementation ("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler-processing:2.6.1")
    implementation ("androidx.room:room-ktx:2.6.1")
    //kapt --> ksp
//    kapt("androidx.room:room-compiler:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("com.github.bumptech.glide:glide:4.16.0")

    
    // on-device AI 관련 의존성
    implementation(libs.mediapipe.tasks.genai)
    implementation(libs.mediapipe.tasks.vision)


    // 🔥 Firebase BOM (버전 기준점)
    implementation(platform("com.google.firebase:firebase-bom:34.7.0"))

    // 필요한 Firebase 모듈만 선택
    implementation("com.google.firebase:firebase-database")   // Realtime DB
     implementation("com.google.firebase:firebase-auth")    // Auth (선택)
     implementation("com.google.firebase:firebase-messaging") // FCM (선택)

    implementation("com.firebaseui:firebase-ui-auth:9.0.0")

// Also add the dependencies for the Credential Manager libraries and specify their versions
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

}