// 파일: settings.gradle.kts

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        // Kotlin Gradle Plugin, Android Gradle Plugin을 내려받기 위함
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // MPAndroidChart 같은 라이브러리를 내려받기 위해 JitPack을 추가합니다
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MuscleMate"
include(":app")
