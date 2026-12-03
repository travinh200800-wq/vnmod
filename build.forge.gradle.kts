plugins {
    java
    id("net.minecraftforge.gradle")
}

val mcVersion = property("minecraft_version").toString()
val modVersion = rootProject.property("mod_version").toString()
val forgeVersion = property("forge_version").toString()
val javaVer = property("java_version").toString().toInt()
val isLegacy = !mcVersion.startsWith("26.")
val isLegacyWorldgen = !mcVersion.startsWith("26.3")
val isPre1214 = mcVersion in setOf("1.21", "1.21.1", "1.21.2", "1.21.3")
val isPre1212 = mcVersion in setOf("1.21", "1.21.1")

group = rootProject.property("mod_group").toString()
version = "$modVersion+$mcVersion-forge"

base {
    archivesName = "vnmod"
}

repositories {
    mavenCentral()
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$mcVersion-$forgeVersion"))
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.current())
    sourceCompatibility = JavaVersion.toVersion(javaVer)
    targetCompatibility = JavaVersion.toVersion(javaVer)
}

minecraft {
    mappings("official", mcVersion)

    runs {
        configureEach {
            workingDir.convention(layout.projectDirectory.dir("run"))
            systemProperty("forge.logging.console.level", "info")
        }
        register("client") {
            systemProperty("forge.enabledGameTestNamespaces", "vnmod")
        }
        register("server") {
            systemProperty("forge.enabledGameTestNamespaces", "vnmod")
            args("--nogui")
        }
    }
}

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
        "data/vnmod/worldgen/placed_feature/**"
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
        "forge_version_range" to project.property("forge_version_range").toString(),
        "java_version" to minOf(javaVer, 21).toString()
    )
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml", "data/vnmod/neoforge/**")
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

    filesMatching(listOf("META-INF/mods.toml", "vnmod.mixins.json")) {
        expand(replaceProps)
    }
}

tasks.jar {
    manifest {
        attributes(
            "MixinConfigs" to "vnmod.mixins.json"
        )
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVer)
    options.encoding = "UTF-8"
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    from(tasks.jar.map { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
    dependsOn(tasks.build)
}