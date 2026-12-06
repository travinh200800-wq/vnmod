import org.gradle.api.tasks.bundling.AbstractArchiveTask

plugins {
    id("net.fabricmc.fabric-loom-remap")
}

val mcVersion = property("minecraft_version").toString()
val modVersion = rootProject.property("mod_version").toString()
val loaderVersion = property("loader_version").toString()
val fabricApiVersion = property("fabric_api_version").toString()
val javaVer = property("java_version").toString().toInt()
val isLegacy = !mcVersion.startsWith("26.")
val isPre1214 = mcVersion in setOf("1.21", "1.21.1", "1.21.2", "1.21.3")
val isPre1212 = mcVersion in setOf("1.21", "1.21.1")

group = rootProject.property("mod_group").toString()
version = "$modVersion+$mcVersion-fabric"

base {
    archivesName = "vnmod"
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    val jeiCoords = when (mcVersion) {
        "1.21", "1.21.1" -> "1.21.1" to "19.21.1.311"
        "1.21.5" -> "1.21.5" to "21.4.0.25"
        "1.21.8" -> "1.21.8" to "24.2.0.6"
        "1.21.11" -> "1.21.11" to "27.17.0.53"
        else -> null
    }
    if (jeiCoords != null) {
        compileOnly("mezz.jei:jei-${jeiCoords.first}-common-api:${jeiCoords.second}")
        compileOnly("mezz.jei:jei-${jeiCoords.first}-fabric-api:${jeiCoords.second}")
    }
}

loom {
    mods {
        register("vnmod") {
            sourceSet(sourceSets.main.get())
        }
    }
}

if (isLegacy) {
    sourceSets.main.get().resources.exclude(
        "data/vnmod/worldgen/feature/**",
        "data/vnmod/worldgen/placed_feature/**",
        "data/vnmod/loot_table/**",
        "data/vnmod/structure/**",
        "data/vnmod/trade_set/**",
        "data/vnmod/villager_trade/**",
        "data/vnmod/tags/villager_trade/**"
    )
}
if (isPre1214) {
    sourceSets.main.get().resources.exclude("assets/vnmod/items/**")
}
if (isPre1212) {
    sourceSets.main.get().resources.exclude("data/vnmod/recipe/**")
}

tasks.processResources {
    val mc = project.property("minecraft_version").toString()
    val entrypoint = if (mc.startsWith("26.")) {
        "com.condoi.vnmod.platform.FabricModEntrypoint"
    } else {
        "com.condoi.vnmod.platform.FabricLegacyModEntrypoint"
    }
    val replaceProps = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to mc,
        "loader_version" to project.property("loader_version").toString(),
        "java_version" to project.property("java_version").toString(),
        "fabric_entrypoint" to entrypoint,
        "compat_entrypoints" to ""
    )
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "data/vnmod/neoforge/**", "data/vnmod/forge/**")
    if (isLegacy) {
        from(rootProject.file("src/main/resources-legacy"))
    }
    if (isPre1214) {
        from(rootProject.file("src/main/resources-1_21_1"))
    }
    if (isPre1212) {
        from(rootProject.file("src/main/resources-1_21"))
    }
    inputs.properties(replaceProps)

    filesMatching(listOf("fabric.mod.json", "vnmod.mixins.json")) {
        expand(replaceProps)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVer)
    options.encoding = "UTF-8"
}

java {
    sourceCompatibility = JavaVersion.toVersion(javaVer)
    targetCompatibility = JavaVersion.toVersion(javaVer)
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    from(tasks.named<AbstractArchiveTask>("remapJar").flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
    dependsOn(tasks.build)
}
