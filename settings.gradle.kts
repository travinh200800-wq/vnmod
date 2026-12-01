pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.minecraftforge.net/") { name = "MinecraftForge" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
}

rootProject.name = "vnmod"

stonecutter {
    create(rootProject) {
        fun match(mc: String, vararg loaders: String) {
            loaders.forEach { loader ->
                val script = if (loader == "fabric" && mc.startsWith("26.")) {
                    "build.fabric-unobf.gradle.kts"
                } else {
                    "build.$loader.gradle.kts"
                }
                version("$mc-$loader", mc).buildscript = script
            }
        }

        match("26.3", "fabric", "neoforge", "forge")
        match("26.2", "fabric", "neoforge", "forge")
        match("26.1.2", "fabric", "neoforge", "forge")
        match("26.1.1", "fabric", "neoforge", "forge")
        match("26.1", "fabric", "neoforge", "forge")
        match("1.21.11", "fabric", "neoforge", "forge")
        match("1.21.10", "fabric", "neoforge", "forge")
        match("1.21.9", "fabric", "neoforge", "forge")
        match("1.21.8", "fabric", "neoforge", "forge")
        match("1.21.7", "fabric", "neoforge", "forge")
        match("1.21.6", "fabric", "neoforge", "forge")
        match("1.21.5", "fabric", "neoforge", "forge")
        match("1.21.4", "fabric", "neoforge", "forge")
        match("1.21.3", "fabric", "neoforge", "forge")
        match("1.21.2", "fabric", "neoforge")
        match("1.21.1", "fabric", "neoforge", "forge")
        match("1.21", "fabric", "neoforge", "forge")

        vcsVersion = "26.3-fabric"
    }
}
