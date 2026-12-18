import net.fabricmc.loom.task.RemapJarTask
import org.gradle.api.tasks.compile.JavaCompile
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    java
    id("gg.essential.loom") version "0.10.0.5"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

evaluationDependsOn(":client")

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

val remapTool by configurations.creating

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
    remapTool("org.ow2.asm:asm:9.3")
    remapTool("org.ow2.asm:asm-commons:9.3")
    remapTool("org.ow2.asm:asm-tree:9.3")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "5000", "-nowarn"))
}

tasks.processResources {
    dependsOn(":client:remapJar")
    from(project(":client").layout.buildDirectory.file("libs/raven_dump.jar")) {
        rename { "raven_dump.jar" }
    }
}

tasks.jar {
    manifest.attributes(
        "Manifest-Version" to "1.0",
        "FMLCorePlugin" to "xyz.daikirai.raven.tweaker.CoreMod",
        "ForceLoadAsMod" to "true",
        "FMLCorePluginContainsFMLMod" to "true",
        "ModSide" to "CLIENT"
    )
}

tasks.named<RemapJarTask>("remapJar") {
    input.set(tasks.jar.flatMap { it.archiveFile })
    destinationDirectory.set(layout.buildDirectory.dir("remap"))
    archiveFileName.set("ravencrack-raw.jar")
    // Gradle 8.14 runs the subclass @TaskAction (doTask) before Jar's copy action.
    // Swap them so copy runs first and Loom's remapper writes the final archive last.
    val actionList = actions
    if (actionList.size == 2) {
        actionList.add(actionList.removeAt(0))
    }
}

val remapToolClasses = layout.buildDirectory.dir("remap-tool/classes")

val compileRemapTool by tasks.registering(JavaCompile::class) {
    description = "Compiles the build-time JNIC native-name remapper."
    source(fileTree("tools").matching { include("*.java") })
    classpath = remapTool
    destinationDirectory.set(remapToolClasses)
    options.encoding = "UTF-8"
    javaCompiler.set(javaToolchains.compilerFor {
        languageVersion.set(JavaLanguageVersion.of(8))
    })
}

val rawRemappedJar = layout.buildDirectory.file("remap/ravencrack-raw.jar")
val finalLoaderJar = layout.buildDirectory.file("libs/ravencrack.jar")
val nativeMappingFile = file("runtime-remap.tsv")

// The JNIC native library was built against the original obfuscated
// StringObfuscator and its NativeBridge inner thread helper. The reconstructed
// source only contains the Java-visible subset (the deobfuscated baseline
// stripped native-facing fields and methods). Overlay the original class files
// after name remapping so JNI field/method lookups match the native library.
val nativeOverlayDir = file("native-overlay")
val stringObfuscatorOverlayTarget =
    "IIlllIllIIIlllIIllIllllIlIlIlIlIIllllIIIIllllIllIIlllIIllIlIIIIIIIIIIIllIIllIIIllIllIlIlIlIllIlIllllIlllIIIllllIlllIlIlllllIIIlIIIIllllIlllIllIllIlIIlIlIllIIIlIlIlIllIlIIIlIlIIIlIlIIIllIIlllIlllllllII.class"
val nativeBridgeInnerOverlayTarget =
    "IllIIlllIlIIlllIlIIIllIlIlIlIlIllIllIlIIlIIIIIIllllllIlIIIlllllIllIllIIlIllIIlIlIIllIIIlllllIIIIIllIlIlIlIllIllllIIIIIIllIIlllIlIlIlIlIIIllIIIIllIlllllIllIllIlIIlllIllllIIIIlllIIlllIIlllllIIlIllIIlIlI\$llIllIlIIlIIllIIlllIIIIIlIlllIlIIIIIIlIlllllllIllIIIllIllIIIlIllIllIlIIIIIlllIllIIIlIIllIIllllllllIllIlllIlIIIIIIIIIIIIIlIlIIIIllllllIlIIIllIllIIllIIllllIlIlIlIllIlIllIllIIllIIllIIIIIIlIIIIllllIlIlIII.class"
val stringObfuscatorOverlay = nativeOverlayDir.resolve("StringObfuscator.jnic.class")
val nativeBridgeInnerOverlay = nativeOverlayDir.resolve("NativeBridgeInner.jnic.class")

val remapNativeNames by tasks.registering(JavaExec::class) {
    group = "build"
    description = "Restores original JNIC class/field/method names in the loader jar."
    dependsOn(tasks.named("remapJar"), compileRemapTool)
    inputs.file(rawRemappedJar)
    inputs.file(nativeMappingFile)
    inputs.files(stringObfuscatorOverlay, nativeBridgeInnerOverlay)
    outputs.file(finalLoaderJar)
    classpath = files(remapToolClasses) + remapTool
    mainClass.set("NativeNameRemapper")
    args(
        rawRemappedJar.get().asFile.absolutePath,
        finalLoaderJar.get().asFile.absolutePath,
        nativeMappingFile.absolutePath
    )
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(8))
    })

    doLast {
        val jarFile = finalLoaderJar.get().asFile
        val tempFile = File(jarFile.parentFile, jarFile.name + ".overlay.tmp")
        val overlays = mapOf(
            stringObfuscatorOverlayTarget to stringObfuscatorOverlay,
            nativeBridgeInnerOverlayTarget to nativeBridgeInnerOverlay
        )
        val seen = mutableSetOf<String>()

        ZipFile(jarFile).use { zipIn ->
            ZipOutputStream(FileOutputStream(tempFile)).use { zipOut ->
                val entries = zipIn.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val replacement = overlays[entry.name]
                    val bytes = if (replacement != null) {
                        seen.add(entry.name)
                        replacement.readBytes()
                    } else {
                        zipIn.getInputStream(entry).use { it.readBytes() }
                    }
                    val outEntry = ZipEntry(entry.name)
                    outEntry.time = entry.time
                    zipOut.putNextEntry(outEntry)
                    zipOut.write(bytes)
                    zipOut.closeEntry()
                }

                // The inner helper class is absent from the reconstructed source
                // and remapped jar; add it from the original loader jar.
                if (nativeBridgeInnerOverlayTarget !in seen) {
                    val outEntry = ZipEntry(nativeBridgeInnerOverlayTarget)
                    outEntry.time = nativeBridgeInnerOverlay.lastModified()
                    zipOut.putNextEntry(outEntry)
                    zipOut.write(nativeBridgeInnerOverlay.readBytes())
                    zipOut.closeEntry()
                }
            }
        }

        if (stringObfuscatorOverlayTarget !in seen) {
            tempFile.delete()
            throw GradleException(
                "Native overlay target not found in remapped jar: $stringObfuscatorOverlayTarget"
            )
        }

        Files.move(
            tempFile.toPath(),
            jarFile.toPath(),
            StandardCopyOption.REPLACE_EXISTING
        )
    }
}

tasks.named("assemble") {
    dependsOn(remapNativeNames)
}

tasks.named("build") {
    dependsOn(remapNativeNames)
}
