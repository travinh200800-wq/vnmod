plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT" apply false
    id("net.neoforged.moddev") version "2.0.149" apply false
    id("net.minecraftforge.gradle") version "7.0.41" apply false
}

stonecutter active "26.3-fabric"

stonecutter parameters {
    val loader = current.project.substringAfterLast('-')
    constants.match(loader, "fabric", "neoforge", "forge")
    constants["forgelike"] = loader != "fabric"
    val mcVer = current.version
    constants["jei"] = (mcVer == "1.21" || mcVer == "1.21.1") ||
        (loader != "forge" && mcVer in setOf("1.21.5", "1.21.8", "1.21.11", "26.1.2", "26.2", "26.3"))

    replacements {
        string(current.parsed < "1.21.11") {
            replace("net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation")
            replace("Identifier", "ResourceLocation")
            replace(".identifier()", ".location()")
            replace("::identifier", "::location")
            replace("net.minecraft.world.entity.npc.villager.", "net.minecraft.world.entity.npc.")
            replace("net/minecraft/world/entity/npc/villager/", "net/minecraft/world/entity/npc/")
        }
        string(current.parsed < "1.21.9") {
            replace(".noCollision()", ".noCollission()")
        }
        string(current.parsed < "1.21.5") {
            replace("MobEffects.SPEED", "MobEffects.MOVEMENT_SPEED")
            replace("MobEffects.SLOWNESS", "MobEffects.MOVEMENT_SLOWDOWN")
            replace("MobEffects.HASTE", "MobEffects.DIG_SPEED")
            replace("MobEffects.STRENGTH", "MobEffects.DAMAGE_BOOST")
            replace("MobEffects.RESISTANCE", "MobEffects.DAMAGE_RESISTANCE")
            replace("MobEffects.JUMP_BOOST", "MobEffects.JUMP")
            replace("MobEffects.NAUSEA", "MobEffects.CONFUSION")
        }
        string(current.parsed < "1.21.2") {
            replace("net.minecraft.world.item.ItemUseAnimation;", "net.minecraft.world.item.UseAnim;")
            replace("ItemUseAnimation ", "UseAnim ")
            replace("ItemUseAnimation.", "UseAnim.")
            replace("net.minecraft.world.entity.EntitySpawnReason;", "net.minecraft.world.entity.MobSpawnType;")
            replace("EntitySpawnReason.", "MobSpawnType.")
            replace("SoundEvents.GENERIC_EAT.value()", "SoundEvents.GENERIC_EAT")
            replace("SoundEvents.GENERIC_DRINK.value()", "SoundEvents.GENERIC_DRINK")
        }
    }
}

stonecutter tasks {
    order("buildAndCollect")
}

tasks.register("chiseledBuild") {
    group = "project"
    dependsOn(stonecutter.tasks.named("buildAndCollect").map { it.values })
}

allprojects {
    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.blamejared.com/") { name = "Jared's Maven (JEI)" }
        maven("https://maven.shedaniel.me/") { name = "Shedaniel Maven (REI)" }
    }
}

subprojects {
    tasks.withType<org.gradle.language.jvm.tasks.ProcessResources>().configureEach {
        duplicatesStrategy = org.gradle.api.file.DuplicatesStrategy.INCLUDE
    }
}
