plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.erickmacena.retome.fixture"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.erickmacena.retome.fixture"
        minSdk = 36
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    dependencyLocking {
        lockAllConfigurations()
    }
}
