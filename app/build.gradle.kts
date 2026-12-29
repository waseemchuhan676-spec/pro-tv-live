plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.protvlive.app"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.protvlive.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 28
        versionName = "2.8.0"
    }
    signingConfigs {
        create("permanent") {
            val ks = System.getenv("PROTV_KEYSTORE_PATH")
            if (!ks.isNullOrBlank()) {
                storeFile = file(ks)
                storePassword = System.getenv("PROTV_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PROTV_KEY_ALIAS") ?: "protvlive"
                keyPassword = System.getenv("PROTV_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            if (!System.getenv("PROTV_KEYSTORE_PATH").isNullOrBlank()) signingConfig = signingConfigs.getByName("permanent")
            isMinifyEnabled = true; isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            if (!System.getenv("PROTV_KEYSTORE_PATH").isNullOrBlank()) signingConfig = signingConfigs.getByName("permanent")
        }
    }
    lint { checkReleaseBuilds = false }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation(kotlin("stdlib")) }
