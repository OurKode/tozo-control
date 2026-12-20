plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

// Semantic Versioning Configuration (SemVer 2.0.0)
// Formula: versionCode = MAJOR * 10000 + MINOR * 100 + PATCH
val versionMajor = 1
val versionMinor = 6
val versionPatch = 0

android {
    namespace = "com.ourkode.tozocontrol"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.ourkode.tozocontrol"
        minSdk = 26
        targetSdk = 36

        versionCode = versionMajor * 10000 + versionMinor * 100 + versionPatch
        versionName = "$versionMajor.$versionMinor.$versionPatch"
    }

    val globalStorePath = findProperty("GLOBAL_KEYSTORE_PATH") as? String
    val globalStorePass = findProperty("GLOBAL_KEYSTORE_PASS") as? String
    val globalKeyAlias = findProperty("GLOBAL_KEY_ALIAS") as? String
    val globalKeyPass = findProperty("GLOBAL_KEY_PASS") as? String
    val hasGlobalSigning = !globalStorePath.isNullOrBlank() &&
        !globalStorePass.isNullOrBlank() &&
        !globalKeyAlias.isNullOrBlank() &&
        !globalKeyPass.isNullOrBlank() &&
        file(globalStorePath).exists()

    if (hasGlobalSigning) {
        signingConfigs {
            create("shared") {
                storeFile = file(globalStorePath!!)
                storePassword = globalStorePass
                keyAlias = globalKeyAlias
                keyPassword = globalKeyPass
            }
        }
    }

    buildTypes {
        debug {
            if (hasGlobalSigning) {
                signingConfig = signingConfigs.getByName("shared")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasGlobalSigning) {
                signingConfig = signingConfigs.getByName("shared")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
      compose = true
      aidl = false
      buildConfig = false
      shaders = false
    }

    packaging {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
        excludes += "/META-INF/*.version"
        excludes += "/META-INF/*.properties"
        excludes += "/META-INF/*.txt"
      }
    }

    testOptions {
      unitTests.all {
        it.maxParallelForks = 1
        it.jvmArgs("-Xmx512m", "-XX:MaxMetaspaceSize=192m")
      }
    }
}

base {
    archivesName.set("TOZO-Control-v$versionMajor.$versionMinor.$versionPatch-AeroSound3")
}





kotlin {
    jvmToolchain(21)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)
}
