// 파일: build.gradle.kts (프로젝트 최상위)

buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.0.2")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.8.20")
    }
}

// 이 파일에는 plugins{} 블록을 두지 않습니다.
