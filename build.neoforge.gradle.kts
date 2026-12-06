plugins {
    id("net.neoforged.moddev")
}

val mcVersion = property("minecraft_version").toString()
val modVersion = rootProject.property("mod_version").toString()
val neoVersion = property("neo_version").toString()
val mcRange = property("minecraft_version_range").toString()
val neoRange = property("neo_version_range").toString()
val javaVer = property("java_version").toString().toInt()

group = rootProject.property("mod_group").toString()
version = "$modVersion+$mcVersion-neoforge"

base {
    archivesName = "vnmod"
}

dependencies {
    val jeiCoords = when (mcVersion) {
        "1.21", "1.21.1" -> "1.21.1" to "19.21.1.311"
        "1.21.5" -> "1.21.5" to "21.4.0.25"
        "1.21.8" -> "1.21.8" to "24.2.0.6"
        "1.21.11" -> "1.21.11" to "27.17.0.53"
        "26.1.2" -> "26.1.2" to "29.19.0.52"
        "26.2" -> "26.2" to "30.20.0.154"
        "26.3" -> "26.3" to "31.17.0.108"
        else -> null
    }
    if (jeiCoords != null) {
        compileOnly("mezz.jei:jei-${jeiCoords.first}-common-api:${jeiCoords.second}")
        compileOnly("mezz.jei:jei-${jeiCoords.first}-neoforge-api:${jeiCoords.second}")
    }
    if (mcVersion == "26.3") {
        compileOnly("me.shedaniel:RoughlyEnoughItems-api-neoforge:26.3.824")
        compileOnly("me.shedaniel.cloth:basic-math:0.6.1")
        compileOnly("dev.architectury:architectury-neoforge:22.0.3")
    }
}

neoForge {
    version = neoVersion

    runs {
        register("client") {
            client()
        }
        register("server") {
            server()
            programArgument("--nogui")
        }
    }

    mods {
        register("vnmod") {
            sourceSet(sourceSets.main.get())
        }
    }
}

val isLegacy = !mcVersion.startsWith("26.")
val isLegacyWorldgen = !mcVersion.startsWith("26.3")
val isPre1214 = mcVersion in setOf("1.21", "1.21.1", "1.21.2", "1.21.3")
val isPre1212 = mcVersion in setOf("1.21", "1.21.1")

if (isLegacy) {
    sourceSets.main.get().resources.exclude(
        "data/vnmod/trade_set/**",
        "data/vnmod/villager_trade/**",
        "data/vnmod/tags/villager_trade/**"
    )
}
if (isLegacyWorldgen) {
    sourceSets.main.get().resources.exclude(
        "data/vnmod/worldgen/feature/**",
        "data/vnmod/worldgen/placed_feature/**",
        "data/vnmod/loot_table/**",
        "data/vnmod/structure/**"
    )
}
if (isPre1214) {
    sourceSets.main.get().resources.exclude("assets/vnmod/items/**")
}
if (isPre1212) {
    sourceSets.main.get().resources.exclude("data/vnmod/recipe/**")
}

tasks.processResources {
    val replaceProps = mapOf(
        "version" to project.version.toString(),
        "minecraft_version_range" to project.property("minecraft_version_range").toString(),
        "neo_version_range" to project.property("neo_version_range").toString(),
        "java_version" to project.property("java_version").toString()
    )
    exclude("fabric.mod.json", "META-INF/mods.toml", "data/vnmod/forge/**")
    if (isLegacyWorldgen) {
        from(rootProject.file("src/main/resources-legacy"))
    }
    if (isPre1214) {
        from(rootProject.file("src/main/resources-1_21_1"))
    }
    if (isPre1212) {
        from(rootProject.file("src/main/resources-1_21"))
    }
    inputs.properties(replaceProps)

    filesMatching(listOf("META-INF/neoforge.mods.toml", "vnmod.mixins.json")) {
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
