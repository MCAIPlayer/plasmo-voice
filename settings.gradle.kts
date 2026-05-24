import org.gradle.kotlin.dsl.support.listFilesOrdered

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenLocal()
        mavenCentral()
        google()

        maven("https://jitpack.io/")
        maven("https://maven.fabricmc.net")

        maven("https://maven.architectury.dev/")
        maven("https://repo.essential.gg/repository/maven-public")
        maven("https://maven.minecraftforge.net")
        maven("https://repo.plasmoverse.com/releases")
        maven("https://repo.plasmoverse.com/snapshots")
    }

    plugins {
        val egtVersion = "0.8.5-SNAPSHOT"
        id("gg.essential.defaults") version egtVersion
        id("gg.essential.multi-version.root") version egtVersion
    }
}

rootProject.name = "PlasmoVoice"

// Protocol
include("protocol")

// API
file("api").listFilesOrdered {
    return@listFilesOrdered it.isDirectory && it.name != "build"
}.forEach {
    include("api:${it.name}")
}

// Common
include("common")

include("client")
project(":client").apply {
    projectDir = file("client/")
    buildFileName = "root.gradle.kts"
}

// Limit which client subprojects are loaded.
// The Essential preprocess chain requires the mainProject (1.19.4-fabric) and the chain to the target (1.21.1-neoforge).
val targetVersions = setOf(
    "1.21.1-neoforge",
    "1.21.1-fabric",
    "1.20.4-fabric",
    "1.20.1-fabric",
    "1.19.4-fabric"
)
file("client").listFilesOrdered {
    return@listFilesOrdered it.isDirectory && it.name.contains("-") && targetVersions.contains(it.name)
}.forEach {
    include("client:${it.name}")
    project(":client:${it.name}").apply {
        projectDir = file("client/${it.name}")
        buildFileName = "../build.gradle.kts"
    }
}

// Server-Proxy Common (Module for common code between server and proxy implementations)
include("server-proxy-common")

// Server — only include common for this build
include("server:common")
