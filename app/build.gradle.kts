import groovy.json.JsonSlurper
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
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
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
    debugImplementation(libs.androidx.compose.ui.test.manifest)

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

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

val releaseR8MappingDirectory = layout.buildDirectory.dir("outputs/mapping/release")
val releaseApkDirectory = layout.buildDirectory.dir("outputs/apk/release")
val releaseBundleDirectory = layout.buildDirectory.dir("outputs/bundle/release")

tasks.register("validateReleaseR8Configuration") {
    group = "verification"
    description = "Validates release R8 rules and outputs for app-critical frameworks."
    dependsOn("minifyReleaseWithR8")
    inputs.dir(releaseR8MappingDirectory)

    doLast {
        val mappingDirectory = releaseR8MappingDirectory.get().asFile
        fun readMappingOutput(name: String): String {
            val file = mappingDirectory.resolve(name)
            check(file.isFile) { "Missing release R8 output: ${file.absolutePath}" }
            return file.readText()
        }

        val configuration = readMappingOutput("configuration.txt")
        val seeds = readMappingOutput("seeds.txt")
        val mapping = readMappingOutput("mapping.txt")
        val missingRules = mappingDirectory.resolve("missing_rules.txt")

        val checks = listOf(
            "app ProGuard rules file is merged" to configuration.contains("app/proguard-rules.pro"),
            "Compose consumer rules are merged" to configuration.contains("androidx.compose.**.*"),
            "CameraX Camera2 provider is kept" to configuration.contains("androidx.camera.camera2.Camera2Config\$DefaultProvider"),
            "CameraX metadata holder is retained" to seeds.contains("androidx.camera.core.impl.MetadataHolderService"),
            "ML Kit MediaPipe proto fields are kept" to configuration.contains("com.google.android.gms.internal.mlkit_vision_mediapipe.zzkr"),
            "ML Kit pose registrar is retained" to seeds.contains("com.google.mlkit.vision.pose.internal.PoseRegistrar"),
            "Room database constructor rule is merged" to configuration.contains("extends androidx.room.RoomDatabase"),
            "Room generated database implementation is retained" to seeds.contains("com.repcount.app.data.RepCountDatabase_Impl"),
            "MainActivity remains manifest-addressable" to mapping.contains("com.repcount.app.MainActivity -> com.repcount.app.MainActivity:"),
            "Pose analyzer remains available after optimization" to mapping.contains("com.repcount.app.data.tracking.PoseAnalyzer ->"),
            "R8 emitted no missing-rules report" to (!missingRules.exists() || missingRules.length() == 0L),
        )
        val failures = checks.filterNot { (_, passed) -> passed }.joinToString(separator = "\n") { (name, _) ->
            "- $name"
        }
        check(failures.isEmpty()) {
            "Release R8 validation failed:\n$failures"
        }
    }
}

tasks.matching { it.name == "assembleRelease" }.configureEach {
    finalizedBy("validateReleaseR8Configuration")
}

tasks.matching { it.name == "bundleRelease" }.configureEach {
    finalizedBy("validateReleaseR8Configuration")
}

tasks.register("validateShipReadyReleaseArtifact") {
    group = "verification"
    description = "Fails unless the release artifact is signed and safe to treat as ship-ready."
    dependsOn("assembleRelease", "validateReleaseR8Configuration")
    inputs.dir(releaseApkDirectory)

    doLast {
        val outputDirectory = releaseApkDirectory.get().asFile
        val metadataFile = outputDirectory.resolve("output-metadata.json")
        check(metadataFile.isFile) {
            "Missing release artifact metadata: ${metadataFile.absolutePath}"
        }

        val metadata = JsonSlurper().parse(metadataFile) as Map<*, *>
        val elements = metadata["elements"] as? List<*>
        val element = elements?.singleOrNull() as? Map<*, *>
        val outputFileName = element?.get("outputFile") as? String
        val outputFile = outputFileName?.let(outputDirectory::resolve)
        val artifactType = metadata["artifactType"] as? Map<*, *>
        val versionCode = (element?.get("versionCode") as? Number)?.toInt()

        val checks = listOf(
            "release signing config is present" to hasReleaseSigningConfig,
            "artifact type is APK" to (artifactType?.get("type") == "APK"),
            "variant is release" to (metadata["variantName"] == "release"),
            "applicationId is com.repcount.app" to (metadata["applicationId"] == "com.repcount.app"),
            "versionCode matches Gradle configuration" to (versionCode == appVersionCode),
            "versionName matches Gradle configuration" to (element?.get("versionName") == appVersionName),
            "exactly one release artifact is declared" to (element != null),
            "release artifact file exists" to (outputFile?.isFile == true),
            "artifact name is not debug-like" to (outputFileName?.contains("debug", ignoreCase = true) == false),
            "artifact name is not unsigned" to (outputFileName?.contains("unsigned", ignoreCase = true) == false),
        )
        val failures = checks.filterNot { (_, passed) -> passed }.joinToString(separator = "\n") { (name, _) ->
            "- $name"
        }
        check(failures.isEmpty()) {
            "Ship-ready release artifact validation failed:\n" +
                "$failures\n\n" +
                "Local unsigned release builds are allowed for verification. Configure release " +
                "signing and rerun `./gradlew validateShipReadyReleaseArtifact` before treating " +
                "an artifact as upload-ready."
        }
    }
}

tasks.register("validateShipReadyReleaseBundle") {
    group = "verification"
    description = "Fails unless the release App Bundle is signed and safe to treat as Play-ready."
    dependsOn("bundleRelease", "validateReleaseR8Configuration")
    inputs.dir(releaseBundleDirectory)

    doLast {
        val bundleFile = releaseBundleDirectory.get().asFile.resolve("app-release.aab")
        val checks = listOf(
            "release signing config is present" to hasReleaseSigningConfig,
            "release App Bundle exists" to bundleFile.isFile,
            "release App Bundle is non-empty" to (bundleFile.isFile && bundleFile.length() > 0L),
            "release App Bundle uses .aab extension" to bundleFile.name.endsWith(".aab"),
        )
        val failures = checks.filterNot { (_, passed) -> passed }.joinToString(separator = "\n") { (name, _) ->
            "- $name"
        }
        check(failures.isEmpty()) {
            "Release App Bundle validation failed:\n$failures"
        }
    }
}
