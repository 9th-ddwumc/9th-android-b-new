plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "dduw.com.mobile.week10_gini"
    compileSdk = 36

    defaultConfig {
        applicationId = "dduw.com.mobile.week10_gini"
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
    buildFeatures{
        viewBinding = true
        //dataBinding = true
    }

    kapt {
        arguments {
            arg("room.generateSourcesWithRoomBuiltInProcessors", "true")
            // 스키마를 저장할 경로 (선택적이지만 권장됨)
            arg("room.schemaLocation", "$projectDir/schemas")
        }
    }


}

dependencies {
    // 필수 Android/Kotlin 라이브러리
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // ViewPager2 (버전 명시)
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    implementation(libs.firebase.database)

    // Room DB 설정
    val roomVersion = "2.7.0" // Room 버전을 변수로 관리

    // Room Core, Coroutines 지원 (Kotlin Extensions)
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")

    // SQLite 확장
    implementation("androidx.sqlite:sqlite-ktx:2.4.0")

    // 스플래시 화면
    implementation("androidx.core:core-splashscreen:1.0.1")

    // 인디케이터
    implementation("me.relex:circleindicator:2.1.6")

    // 테스트 라이브러리
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.retrofit2:adapter-rxjava2:2.9.0")

    // OkHttp
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")


    //카카오 관련 의존성 추가
    implementation("com.kakao.sdk:v2-all:2.23.1")
    // 전체 모듈 추가, 2.11.0 버전부터 지원
    implementation("com.kakao.sdk:v2-user:2.23.1")
    // 카카오 로그인 API 모듈
    implementation("com.kakao.sdk:v2-share:2.23.1")
}