import java.text.SimpleDateFormat
import java.util.Date
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    alias(libs.plugins.androidx.room)
    id("androidx.baselineprofile")
}

val app_version_index = project.properties["app_version_index"].toString().toInt()
val app_version = project.properties["app_version"].toString()
val localDebugSigningDirectory = File(System.getProperty("user.home"), ".secrets/esjzoneviewer")
val localDebugSigningPropertiesFile = localDebugSigningDirectory.resolve("signing.properties")
val localDebugSigningProperties = Properties().apply {
    if (localDebugSigningPropertiesFile.isFile) {
        localDebugSigningPropertiesFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.breakyuna.esjzone"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.breakyuna.esjzone"
        minSdk = 29
        targetSdk = 37
        versionCode = app_version_index
        versionName = app_version

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        val env = System.getenv()
        val commit = if (env.containsKey("COMMIT_ID")) {
            env["COMMIT_ID"]!!
        } else {
            "Unreachable"
        }
        buildConfigField("String", "APP_VERSION", "\"$app_version\"")
        buildConfigField("String", "BUILD_DATE", "\"${SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Date())}\"")
        buildConfigField("String", "COMMIT_ID", "\"$commit\"")
    }

    signingConfigs {
        create("debugConfig") {
            if (localDebugSigningPropertiesFile.isFile) {
                val requiredProperties = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
                val missingProperties = requiredProperties.filter {
                    localDebugSigningProperties.getProperty(it).isNullOrBlank()
                }
                check(missingProperties.isEmpty()) {
                    "Missing local debug signing properties: ${missingProperties.joinToString()}"
                }
                val localKeystore = localDebugSigningDirectory.resolve(
                    localDebugSigningProperties.getProperty("storeFile")
                )
                check(localKeystore.isFile) { "Local debug keystore not found: $localKeystore" }
                storeFile = localKeystore
                storePassword = localDebugSigningProperties.getProperty("storePassword")
                keyAlias = localDebugSigningProperties.getProperty("keyAlias")
                keyPassword = localDebugSigningProperties.getProperty("keyPassword")
            } else {
                storeFile = file("${rootDir}/debug.keystore")
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        create("performance") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debugConfig")
            matchingFallbacks += "release"
        }
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    room {
        schemaDirectory("$projectDir/schemas")
    }
}

dependencies {
    baselineProfile(project(":baselineprofile"))

    implementation(libs.okhttp)
    implementation(libs.re2j)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.core)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.coil.network.okhttp)
    implementation(libs.compose.shimmer)
    implementation(libs.lottie.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigationevent.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.adaptive)
    implementation(libs.androidx.compose.adaptive.layout)
    implementation(libs.androidx.compose.adaptive.navigation3)
    implementation(libs.gson)
    implementation(libs.jsoup)
    implementation(libs.markwon.core)
    implementation(libs.telephoto.zoomable.image.coil3)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.iconsExtended)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.datastore.preferences)
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")

    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
