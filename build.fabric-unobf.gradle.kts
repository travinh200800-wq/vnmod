plugins {
    id("net.fabricmc.fabric-loom")
}

val mcVersion = property("minecraft_version").toString()
val modVersion = rootProject.property("mod_version").toString()
val loaderVersion = property("loader_version").toString()
val fabricApiVersion = property("fabric_api_version").toString()
val javaVer = property("java_version").toString().toInt()
val isLegacyWorldgen = !mcVersion.startsWith("26.3")

group = rootProject.property("mod_group").toString()
version = "$modVersion+$mcVersion-fabric"

base {
    archivesName = "vnmod"
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    val jeiCoords = when (mcVersion) {
        "26.1.2" -> "26.1.2" to "29.19.0.52"
        "26.2" -> "26.2" to "30.20.0.154"
        "26.3" -> "26.3" to "31.17.0.108"
        else -> null
    }
    if (jeiCoords != null) {
        compileOnly("mezz.jei:jei-${jeiCoords.first}-common-api:${jeiCoords.second}")
        compileOnly("mezz.jei:jei-${jeiCoords.first}-fabric-api:${jeiCoords.second}")
    }
    if (mcVersion == "26.3") {
        compileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:26.3.824")
        compileOnly("me.shedaniel.cloth:basic-math:0.6.1")
        compileOnly("dev.architectury:architectury-fabric:22.0.3")
    }
}

loom {
    mods {
        register("vnmod") {
            sourceSet(sourceSets.main.get())
        }
    }
}

if (isLegacyWorldgen) {
    sourceSets.main.get().resources.exclude(
        "data/vnmod/worldgen/feature/**",
        "data/vnmod/worldgen/placed_feature/**",
        "data/vnmod/loot_table/**",
        "data/vnmod/structure/**"
    )
}

tasks.processResources {
    val replaceProps = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to project.property("minecraft_version").toString(),
        "loader_version" to project.property("loader_version").toString(),
        "java_version" to project.property("java_version").toString(),
        "fabric_entrypoint" to "com.condoi.vnmod.platform.FabricModEntrypoint"
    )
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "data/vnmod/neoforge/**", "data/vnmod/forge/**")
    if (isLegacyWorldgen) {
        from(rootProject.file("src/main/resources-legacy"))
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
    from(tasks.jar.map { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
    dependsOn(tasks.build)
}
