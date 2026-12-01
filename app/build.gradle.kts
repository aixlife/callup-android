plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ai.aixlife.callplaud"
    compileSdk = 36
    defaultConfig {
        applicationId = "ai.aixlife.callplaud"
        minSdk = 33
        targetSdk = 36
        versionCode = 8
        versionName = "0.3.4"
    }
    // 서명은 선택 사항이다. 아래 환경변수를 주면 그 키로 release 를 서명하고, 없으면 서명 안 된 release 가 나온다.
    // 키 파일과 비밀번호는 저장소에 넣지 않는다.
    //   CALLUP_KEYSTORE=/path/to/release.jks CALLUP_KEYSTORE_PASSWORD=... CALLUP_KEY_ALIAS=callup ./gradlew assembleRelease
    val keystorePath = System.getenv("CALLUP_KEYSTORE")
    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("CALLUP_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("CALLUP_KEY_ALIAS") ?: "callup"
                keyPassword = System.getenv("CALLUP_KEY_PASSWORD") ?: System.getenv("CALLUP_KEYSTORE_PASSWORD")
            }
        }
    }
    buildTypes {
        debug {
            // 개발용은 이름·패키지를 달리해 정식 앱 옆에 따로 깔린다
            applicationIdSuffix = ".debug"
            resValue("string", "app_name", "콜업 (개발)")
        }
        release {
            isMinifyEnabled = false
            resValue("string", "app_name", "콜업")
            if (keystorePath != null) signingConfig = signingConfigs.getByName("release")
        }
    }
    buildFeatures { resValues = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }
