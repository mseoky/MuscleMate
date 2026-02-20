plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.musclemate"
    // ▶ compileSdk를 36 → 33으로 변경
    compileSdk = 33

    defaultConfig {
        applicationId = "com.example.musclemate"
        minSdk = 21
        // ▶ targetSdk도 36 → 33으로 변경
        targetSdk = 33

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.8.20")

    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    implementation("androidx.recyclerview:recyclerview:1.3.1")

    // ▶ viewpager2:1.1.0은 compileSdk ≥34가 필요하기 때문에, 33으로 내릴 때는 1.0.0 버전을 사용하세요.
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    implementation("androidx.fragment:fragment-ktx:1.6.1")

    // ▶ MPAndroidChart도 compileSdk 33에서 정상 동작하는 버전을 사용합니다.
    //    3.1.0이 JitPack에서 받아오는데 문제 있다면 “3.0.3” 같은 안정된 버전으로 내려주세요.
    implementation("com.github.PhilJay:MPAndroidChart:3.0.3")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
