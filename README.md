<p align="center">
  <img src="assets/banner.png" alt="Reversed Solutions" width="420">
</p>

<p align="center">
  <img src="assets/deobf-face.jpg" alt="Deobf?" width="23%">
  <img src="assets/deobf-painting.png" alt="Deobf?" width="23%">
  <img src="assets/deobf-boy.gif" alt="Deobf?" width="23%">
  <img src="assets/deobf-bird.jpg" alt="Deobf?" width="23%">
</p>

# Open-BFour — static reconstruction (Forge 1.8.9)

Open-BFour is a multi-module Gradle project containing a static Java reconstruction of the
Raven b4 loader and client for Minecraft 1.8.9 (Forge). This repository is not the official
project and is not affiliated with the original authors; see [NOTICE.md](NOTICE.md).

## Credits

**reconstructed by reversed -- https://discord.gg/gGP5ASQjVC**

We extend our sincere gratitude to PlutoSolutions for developing the crack. He will always be
regarded as a legend in the community, even after his departure from it, and we are grateful for
every crack he has produced. A legend!

## Build outputs

| Artifact | Contents |
| --- | --- |
| `client/build/libs/raven_dump.jar` | remapped internal client, 280 classes |
| `loader/build/libs/ravencrack.jar` | final loader, 307 classes, with the embedded client, Forge manifest (`FMLCorePlugin: xyz.daikirai.raven.tweaker.CoreMod`) and native resources |
| `loader/build/remap/ravencrack-raw.jar` | intermediate Loom output before JNIC name remapping |

## Requirements

- Gradle wrapper 8.14.2 (included in the repository).
- JDK 21 to run Gradle.
- JDK 8 for the Java compilation toolchain.
- Network access or a Loom cache containing Minecraft 1.8.9, Forge `11.15.1.2318`, mappings
  `de.oceanlabs.mcp:mcp_stable:22-1.8.9`, Loom `0.10.0.5`, `architectury-pack200` `0.1.3` and ASM 9.3.

Gradle detects the installed JDK 8 automatically; if needed, point to it in
`~/.gradle/gradle.properties`:

```properties
org.gradle.java.installations.paths=C:\\path\\to\\jdk8
```

## Build

Windows:

```bat
set JAVA_HOME=C:\path\to\jdk-21
gradlew.bat clean build
```

Linux/macOS:

```sh
JAVA_HOME=/path/to/jdk-21 ./gradlew clean build
```

Build steps:

1. `:client:compileJava` and `:client:remapJar` produce `client/build/libs/raven_dump.jar`.
2. `:loader:jar` embeds `raven_dump.jar` and the resources; `:loader:remapJar` produces
   `loader/build/remap/ravencrack-raw.jar`.
3. `:loader:compileRemapTool` and `:loader:remapNativeNames` apply `loader/runtime-remap.tsv` with
   `NativeNameRemapper`, overlay the two `.class` files from `loader/native-overlay/` and produce
   `loader/build/libs/ravencrack.jar`.

## Structure

```text
client/                         internal client (280 .java files, 280 classes)
  build.gradle.kts
  src/main/java/keystrokesmod/
  src/main/resources/mcmod.info
loader/                         loader/coremod (234 .java files)
  build.gradle.kts
  runtime-remap.tsv             semantic names -> original JVM names (209 classes, 1,018 fields, 1,620 methods)
  tools/NativeNameRemapper.java ASM 9.3 remapper run at build time
  native-overlay/               two original .class files overlaid onto the final JAR (see local README)
  src/main/java/                loader, coremod, ASM transformers, handlers and offline bootstrap
  src/main/resources/           Forge manifest, mcmod.info, capes and native payloads
docs/                           client/loader inferred-name tables and build verification
assets/                         "Reversed Solutions" banner and the four README header images
```

## Offline mode

The build removes the external login/license-validation dependency at runtime:

- `keystrokesmod.unnamed.ClientUtils.checkLicense` uses the local premium-response values and makes
  no HTTP request.
- `OfflineClientJar` serves the embedded `raven_dump.jar` through an in-memory `HttpURLConnection`.
- `Main.main` is a no-op: it does not load `ravenhook.dll` and does not start the local HTTP server.
- `OfflineBootstrap` (loader) attaches the embedded client to the `LaunchClassLoader`, runs
  `ReflectionUtils.initReflectionMappings()`, starts `keystrokesmod.unnamed.ClientBootstrap.startClient`
  and wires the `PostInit`, `PreInit` and `ScriptProtected` handlers.
- Optional features triggered manually (Hypixel API, Duels Stats, VPN Status, URL-loaded scripts,
  updater) may still use the network.

## Components that are not open source

This project is not fully "open source":

- The Java code is a static reconstruction of a proprietary product (Raven b4); no license is
  granted for it. See [NOTICE.md](NOTICE.md).
- `loader/native-overlay/*.class` (2 files) are original compiled classes required by
  `remapNativeNames`; no equivalent Java source exists in this repository.
- `loader/src/main/resources/dev/jnic/lib/0406b264-6bdc-49b0-8f6a-68b3a44c3e8d.dat` is the opaque
  JNIC native payload, required at runtime.
- `loader/src/main/resources/ravenhook.dll` is the original JVMTI agent; the offline `Main.main`
  does not load it, but the resource remains in the JAR.
- The capes in `loader/src/main/resources/assets/keystrokesmod/textures/capes/*.png` and
  `gradle/wrapper/gradle-wrapper.jar` are binary assets as well.
- `fi/iki/elonen/NanoHTTPD.java` is a third-party library (BSD 3-Clause); the notice is in
  [NOTICE.md](NOTICE.md).

Minecraft, Forge, MCP mappings, Loom and ASM are not redistributed here; they are downloaded by
Gradle.

## Verification

Details in [docs/VERIFICATION.md](docs/VERIFICATION.md). Summary of the last verified build:
`gradlew.bat clean build` returned `BUILD SUCCESSFUL`; 0 ASM verification errors; 307 classes in
the final loader; 280 classes in the client; the embedded `raven_dump.jar` is identical to the
compiled one; 13 `RegisterNatives` tables resolve 185 native methods; `JNICLoader.z` is present as
a `ByteBuffer`.

In-game test: confirmed by the user on 2026-12-17 on Forge 1.8.9 — the mod loaded, the world
opened and the client was used. The build produced from this folder generates classes byte-identical
to the tested build; only ZIP timestamps change.

## License

No license. The reconstructed Raven code remains subject to the original authors' rights and is
provided for inspection and study only. The NanoHTTPD component is under the BSD 3-Clause license
described in [NOTICE.md](NOTICE.md).
