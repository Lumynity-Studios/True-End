import net.justmili.dslprops.*

plugins {
    alias(libs.plugins.neo.loom)
    id("dslprops-props")
    alias(libs.plugins.publish)
    kotlin("jvm") version "2.4.21"
}

// DO NOT set group = ...!
version = "$modVersion+mc$mcVersion-Forge"
base.archivesName = baseName

val requiredJava: JavaVersion = JavaVersion.VERSION_17

repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net/") // Forge, TerraBlender
    maven("https://maven.parchmentmc.org") // Mappings
    maven("https://repo.spongepowered.org/repository/maven-public/")
    maven("https://maven.su5ed.dev/releases") // Forgified Fabric API
    maven("https://maven.lumynitystudios.net") // Core Libs once we'll put them on forge
    maven("https://repo.nyon.dev/releases") // KotlinLangForge
    maven("https://maven.bawnorton.com/releases") // MixinSquared
    maven("https://maven.enjarai.dev/mirrors") // MixinSquared
    maven("https://api.modrinth.com/maven") // Modrinth maven
}

dependencies {
    minecraft(libs.minecraft.get())
    forgeUserdev("net.minecraftforge:forge:$mcVersion-${libs.versions.forge.get()}:userdev")
    mappings(loom.layered {
        officialMojangMappings()
        parchment("org.parchmentmc.data:parchment-$mcVersion:${libs.versions.parchment.get()}@zip")
    })

    // Forge dependencies go here
    modImplementation(libs.fabric.api)
    implementation(libs.kotlinforge)
    modImplementation("com.github.glitchfiend:TerraBlender-forge:$mcVersion-${property("terrablender")}")

    // Forge doesn't ship MixinExtras or MixinSquared on 1.20.1
    val mixinExtras = libs.versions.mixinextras.get()
    val mixinSquared = libs.versions.mixinsquared.get()
    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:$mixinExtras")!!)
    implementation(include("io.github.llamalad7:mixinextras-forge:$mixinExtras")!!)
    compileOnly(annotationProcessor("com.github.bawnorton.mixinsquared:mixinsquared-common:$mixinSquared")!!)
    implementation(include("com.github.bawnorton.mixinsquared:mixinsquared-forge:$mixinSquared")!!)
}

loom {
    // Adds the config to the jar manifest (MixinConfigs) and to the dev launch
    forgeExtraMixinConfigs.add("true_end.mixins.json")

    mixin {
        useLegacyMixinAp = true
        defaultRefmapName = "true_end.refmap.json"
    }

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
    }

    runConfigs.all {
        jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
        systemProperties.put("forge.logging.markers", "REGISTRIES")
        systemProperties.put("forge.logging.console.level", "debug")
    }
}

java {
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release = requiredJava.majorVersion.toInt()
    }

    processResources {
        filesMatching("META-INF/mods.toml") {
            expand(mapOf(
                "mod_id" to modId,
                "mod_name" to modName,
                "mod_version" to modVersion,
                "mod_description" to modDesc,
                "mod_authors" to modAuthor,
                "mod_license" to modLicense,
                "minecraft_version_constraint" to rootProject.property("minecraft_version_constraint"),
                "forge_version" to libs.versions.forge.get(),
                "fabric_api_version" to libs.fabric.api.get(),
                "kotlin_version" to libs.kotlinforge.get(),
                "terrablender_version" to rootProject.property("terrablender")
            ))
        }
    }

    // Includes the license file in the built mod
    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename { it } }
    }
}

publishMods {
    file = tasks.remapJar.flatMap { it.archiveFile }
    modLoaders.add("forge")

    changelog = readChangelogFromBranch("origin/rep-info", ".Changelogs/$modVersion-Forge.md")

    modrinth {
        accessToken = providers.gradleProperty("modrinth_token")
        projectId = "bK34TYvv"

        minecraftVersions.add(mcVersion)
        environment = CLIENT_AND_SERVER
        // STABLE, BETA, ALPHA
        type = STABLE

        requires("forgified-fabric-api", "millies-core-libs", "kotlin-lang-forge", "terrablender")
    }

    curseforge {
        accessToken = providers.gradleProperty("curseforge_token")
        projectId = "1316002"

        minecraftVersions.add(mcVersion)
        client = true
        server = true
        // STABLE, BETA, ALPHA
        type = STABLE

        requires("forgified-fabric-api", "millies-core-libs", "kotlin-lang-forge", "terrablender")
    }
}
