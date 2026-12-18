import net.fabricmc.loom.task.RemapJarTask

plugins {
    java
    id("gg.essential.loom") version "0.10.0.5"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

loom {
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
    }
}

repositories {
    mavenCentral()
    maven("https://repo.spongepowered.org/repository/maven-public/")
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "5000", "-nowarn"))
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("mcmod.info") {
        expand("version" to project.version)
    }
}

tasks.jar {
    manifest.attributes(
        "Manifest-Version" to "1.0",
        "ModSide" to "CLIENT",
        "FMLCorePluginContainsFMLMod" to "true",
        "ForceLoadAsMod" to "true",
        "FMLCorePlugin" to "xyz.daikirai.raven.tweaker.CoreMod",
        "Author-Note" to "stop looking at the code"
    )
}

tasks.named<RemapJarTask>("remapJar") {
    input.set(tasks.jar.flatMap { it.archiveFile })
    archiveFileName.set("raven_dump.jar")
    // Gradle 8.14 runs the subclass @TaskAction (doTask) before Jar's copy action.
    // Swap them so copy runs first and Loom's remapper writes the final archive last.
    val actionList = actions
    if (actionList.size == 2) {
        actionList.add(actionList.removeAt(0))
    }
}
