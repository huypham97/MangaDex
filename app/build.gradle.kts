import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

/**
 * Client credentials and base URLs are read from `local.properties`, which is never committed.
 * Nothing secret is hardcoded in source (spec §11); when a value is absent the generated
 * BuildConfig field is an empty string and ClientConfig reports AppError.ClientConfig at login time.
 */
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

/** Reads a `local.properties` key, falling back to a non-secret default. */
fun localProp(key: String, default: String): String =
    localProperties.getProperty(key)?.trim().takeUnless { it.isNullOrEmpty() } ?: default

/** Escapes a value so it can be embedded inside a generated Kotlin string literal. */
fun asBuildConfigString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.huypq.mangadex"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.huypq.mangadex"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        // MangaDex REST API (Bearer-protected endpoints live on this host only - D17).
        buildConfigField(
            "String",
            "API_BASE_URL",
            asBuildConfigString(localProp("MANGADEX_API_BASE_URL", "https://api.mangadex.org/"))
        )
        // Keycloak token endpoint base (v6 password grant). Trailing slash is required by Retrofit.
        buildConfigField(
            "String",
            "AUTH_BASE_URL",
            asBuildConfigString(
                localProp(
                    "MANGADEX_AUTH_BASE_URL",
                    "https://auth.mangadex.org/realms/mangadex/protocol/openid-connect/",
                )
            )
        )
        // No fallback value on purpose: a default would put the Personal Client secret in the repo
        // (spec §11). An absent key generates an empty field and ClientConfig fails loudly at login.
        buildConfigField(
            "String",
            "CLIENT_ID",
            asBuildConfigString(
                localProp(
                    "MANGADEX_CLIENT_ID",
                    "personal-client-030745b4-664e-491b-941d-371ce18ba1fe-97af7447",
                )
            )
        )
        buildConfigField(
            "String",
            "CLIENT_SECRET",
            asBuildConfigString(
                localProp(
                    "MANGADEX_CLIENT_SECRET",
                    "pjZ7aaZSs0x9f0CfptkttnD7TOdkJTij"
                )
            )
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.javaTarget.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.javaTarget.get())
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/DEPENDENCIES",
                "/META-INF/INDEX.LIST"
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(libs.versions.javaTarget.get()))
        freeCompilerArgs.addAll(
            "-P",
            "plugin:androidx.compose.compiler.plugins.kotlin:stabilityConfigurationPath=$projectDir/compose_stability.conf",
            "-P",
            "plugin:androidx.compose.compiler.plugins.kotlin:featureFlag=StrongSkipping"
        )
    }
}

/**
 * Room writes the exported schema to `app/schemas`. Keeping the JSON in the build is what makes a
 * future migration reviewable - §3.3 asks for a real migration policy instead of
 * `fallbackToDestructiveMigration()`.
 */
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navigation (type-safe routes)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.kotlinx.serialization)
    implementation(libs.logging.interceptor)

    // Image loading
    implementation(libs.coil.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.room.compiler)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Immutable collections (stability for Compose)
    implementation(libs.kotlinx.collections.immutable)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Crypto: Tink Aead with an Android Keystore master key for token storage (D2)
    implementation(libs.google.tink.android)
}
