pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        maven("https://repo.codemc.io/repository/relativitymc/") {
            name = "RelativityMC" // Neo Loom
        }
        gradlePluginPortal()
    }
}

plugins {
    // Sometimes it is needed to make Gradle run at all, so it doesn't hurt to have
    // (https://github.com/gradle/foojay-toolchains)
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

includeBuild("build-logic")
rootProject.name = "True End"
