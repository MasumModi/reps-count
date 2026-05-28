import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.isFile) {
        localPropertiesFile.inputStream().use { input -> load(input) }
    }
}

fun String?.nonBlankOrNull(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

fun releaseSigningValue(key: String, environmentKey: String): String? =
    providers.gradleProperty("repcount.release.$key").orNull.nonBlankOrNull()
        ?: providers.environmentVariable(environmentKey).orNull.nonBlankOrNull()
        ?: localProperties.getProperty("repcount.release.$key").nonBlankOrNull()

fun appVersionValue(key: String, environmentKey: String): String =
    providers.environmentVariable(environmentKey).orNull.nonBlankOrNull()
        ?: providers.gradleProperty("repcount.$key").orNull.nonBlankOrNull()
        ?: error("Missing required version value: repcount.$key")

val appVersionCode = appVersionValue(
    key = "versionCode",
    environmentKey = "REPCOUNT_VERSION_CODE",
).toIntOrNull()?.takeIf { it > 0 }
    ?: error("repcount.versionCode must be a positive integer.")
val appVersionName = appVersionValue(
    key = "versionName",
    environmentKey = "REPCOUNT_VERSION_NAME",
)
val semanticVersionPattern = Regex("""\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?(?:\+[0-9A-Za-z.-]+)?""")
require(semanticVersionPattern.matches(appVersionName)) {
    "repcount.versionName must use semantic version format, such as 1.0.0 or 1.0.0-beta.1."
}

val releaseStoreFilePath = releaseSigningValue(
    key = "storeFile",
    environmentKey = "REPCOUNT_RELEASE_STORE_FILE",
)
val releaseStorePassword = releaseSigningValue(
    key = "storePassword",
    environmentKey = "REPCOUNT_RELEASE_STORE_PASSWORD",
)
val releaseKeyAlias = releaseSigningValue(
    key = "keyAlias",
    environmentKey = "REPCOUNT_RELEASE_KEY_ALIAS",
)
val releaseKeyPassword = releaseSigningValue(
    key = "keyPassword",
    environmentKey = "REPCOUNT_RELEASE_KEY_PASSWORD",
)
val releaseStoreFile = releaseStoreFilePath?.let(rootProject::file)
val hasReleaseSigningConfig = releaseStoreFile?.isFile == true &&
    releaseStorePassword != null &&
    releaseKeyAlias != null &&
    releaseKeyPassword != null

android {
    namespace = "com.repcount.app"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.repcount.app"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    signingConfigs {
        if (hasReleaseSigningConfig) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        disable.addAll(
            listOf(
                "AndroidGradlePluginVersion",
                "GradleDependency",
                "NewerVersionAvailable",
            )
        )
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.pose.detection.accurate)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
