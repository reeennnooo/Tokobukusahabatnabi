import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun signingProp(propKey: String, envKey: String): String? {
    return keystoreProps.getProperty(propKey)?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(envKey)?.trim()?.takeIf { it.isNotEmpty() }
}

val resolvedVersionCode: Int = (
    providers.gradleProperty("APP_VERSION_CODE").orNull
        ?: System.getenv("APP_VERSION_CODE")
        ?: "1"
    ).trim().toIntOrNull()?.coerceAtLeast(1) ?: 1

val resolvedVersionName: String = (
    providers.gradleProperty("APP_VERSION_NAME").orNull
        ?: System.getenv("APP_VERSION_NAME")
        ?: "1.0.0"
    ).trim().ifEmpty { "1.0.0" }

android {
    namespace = "id.sahabatnabi.tokobuku"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.Toko_buku_sahabat_nabi"
        minSdk = 24
        targetSdk = 36
        versionCode = resolvedVersionCode
        versionName = resolvedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    val requireReleaseSigning = (
        providers.gradleProperty("REQUIRE_RELEASE_SIGNING").orNull
            ?: System.getenv("REQUIRE_RELEASE_SIGNING")
            ?: "false"
        ).equals("true", ignoreCase = true)

    val storeFilePath = signingProp("storeFile", "RELEASE_STORE_FILE")
    val storePass = signingProp("storePassword", "RELEASE_STORE_PASSWORD")
    val keyAliasVal = signingProp("keyAlias", "RELEASE_KEY_ALIAS")
    val keyPass = signingProp("keyPassword", "RELEASE_KEY_PASSWORD")
    val hasCustomReleaseKeystore = !storeFilePath.isNullOrBlank() &&
        !storePass.isNullOrBlank() &&
        !keyAliasVal.isNullOrBlank() &&
        !keyPass.isNullOrBlank() &&
        file(storeFilePath).exists()

    if (requireReleaseSigning && !hasCustomReleaseKeystore) {
        throw GradleException(
            "REQUIRE_RELEASE_SIGNING=true tetapi release keystore tidak ditemukan. " +
                "Pastikan GitHub Secrets SIGNING_KEYSTORE_BASE64, SIGNING_STORE_PASSWORD, " +
                "SIGNING_KEY_ALIAS, dan SIGNING_KEY_PASSWORD sudah diatur."
        )
    }

    signingConfigs {
        if (hasCustomReleaseKeystore) {
            create("release") {
                storeFile = file(storeFilePath!!)
                storePassword = storePass
                keyAlias = keyAliasVal
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Selalu hasilkan APK/AAB bertanda tangan (Upload Keystore untuk Play Store, fallback debug untuk APK lokal).
            signingConfig = if (hasCustomReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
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
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.1")

    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
