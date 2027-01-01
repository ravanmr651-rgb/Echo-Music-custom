@file:Suppress("UnstableApiUsage")

pluginManagement {
    // AGP 9.0.0 bundles R8 9.0.32, which cannot rewrite Kotlin 2.5 metadata.
    // R8 9.4.38 includes Kotlin metadata 2.4.0 support required by Kotlin 2.5.
    buildscript {
        repositories {
            google()
            mavenCentral()
        }
        dependencies {
            classpath("com.android.tools:r8:9.4.38")
        }
    }
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        google()
        mavenCentral()
        maven { setUrl("https://jitpack.io") }
        maven { setUrl("https://maven.aliyun.com/repository/public") }
    }
}

// F-Droid doesn't support foojay-resolver plugin
// plugins {
//     id("org.gradle.toolchains.foojay-resolver-convention") version("1.0.0")
// }

rootProject.name = "echomusic"
include(
    ":app",
    ":innertube",
    ":paxsenixlyrics",
    ":kugou",
    ":betterlyrics",
    ":lrclib",
    ":simpmusic",
    ":youlyplus",
    ":shazamkit",
    ":artistvideo",
    ":canvas",
    ":echomusiccanvas",
    ":applecanvas",
    ":unison",
    ":core",
    ":lyrics",
    ":playback",
    ":usbaudio",
    ":metadata",
    ":dsp-core",
    ":audio-dsp",
    ":domain"
)


// Use a local copy of BravePipe Extractor.
// We assume, that echomusic and BravePipe Extractor have the same parent directory.
// If this is not the case, please change the path in includeBuild().
//
// For this to work you also need to change the implementation in innertube/build.gradle.kts
// to one which does not specify a version.
// From:
//      implementation(libs.newpipe.extractor)
// To:
//      implementation("com.github.bravepipeproject:extractor")
// includeBuild("../BravePipeExtractor") {
//     dependencySubstitution {
//         substitute(module("com.github.bravepipeproject:extractor")).using(project(":extractor"))
//     }
// }
