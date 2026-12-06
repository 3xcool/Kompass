import java.util.Properties

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.androidLint) apply false
    id("com.google.devtools.ksp") version "2.3.0" apply false
    id("com.github.skydoves.navgraph") version "0.3.0" apply false

    id("maven-publish")
    id("signing")
}

// Set version first.
// Resolution order (highest priority first):
//   1. -PkompassVersion=... passed on the Gradle command line (used by CI publish workflow)
//   2. kompassVersion=... in gradle.properties (versioned release default)
//   3. kompassVersion=... in local.properties (legacy fallback)
//   4. literal "1.0.0" fallback
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

val kompassVersion: String =
    (project.findProperty("kompassVersion") as? String)?.takeIf { it.isNotBlank() }
        ?: localProps.getProperty("kompassVersion")
        ?: "1.0.0"
version = kompassVersion

allprojects {
    version = rootProject.version

    repositories {
        google()
        mavenCentral()
    }
}
