
pluginManagement {
    repositories {
        maven {
            url = uri("../local-maven")
        }
        mavenCentral()
        gradlePluginPortal()

        maven("https://maven.architectury.dev/")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net/")

        maven("https://repo.polyfrost.cc/releases/") {
            content {
                includeGroupByRegex("gg\\.essential.*")
            }
        }

        maven("https://repo.essential.gg/repository/maven-public/")
        maven("https://repo.essential.gg/repository/maven-releases/")
        maven("https://oss.sonatype.org/content/repositories/snapshots")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.6.0"
}

rootProject.name = "miuki"
