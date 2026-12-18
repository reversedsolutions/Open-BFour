# Build verification

Environment used for verification (Windows):

- Gradle 8.14.2 through the wrapper (`gradlew.bat`).
- JDK 21 to run Gradle.
- Java 8 toolchain for compilation.

Command:

```bat
set JAVA_HOME=C:\path\to\jdk-21
gradlew.bat clean build
```

Result: `BUILD SUCCESSFUL`.

## Artifacts produced by this verification

| Artifact | Size | SHA-256 | Classes |
| --- | ---: | --- | ---: |
| `loader/build/libs/ravencrack.jar` | 5,498,081 bytes | `af075e5db7b74913374d5658ddde56b784b8093349f30855a425783fdce18818` | 307 |
| `client/build/libs/raven_dump.jar` | 769,429 bytes | `a1bbb18876d46c60ca4b46dba2694bb530ca9b9413361b6ae6c7d1ad5bd842cd` | 280 |

Hashes can change between builds because of ZIP timestamps; size and class counts are the stable
points. The build also produces `loader/build/remap/ravencrack-raw.jar` (intermediate).

The build tested in-game was made in the original workspace before copying to this folder:
`ravencrack.jar` 5,497,340 bytes (`e72ba21ffd1d1fb74fd2bba0a91f2b170aecd83d4e8f048e76cdc9a94b593fcc`)
and `raven_dump.jar` 769,429 bytes
(`aaba2e04def68de5556e111ce75016e8f8cbd47e94aacbd6f1af3c0ee31cacff`). An entry-by-entry comparison
showed 0 differences in class bytes and other resources; the only difference is the `raven_dump.jar`
embedded in the loader, which differs only in ZIP entry timestamps.

## Checks performed

- `VerifyJarAsm` (ASM 9.3, `CheckClassAdapter`):
  - `ravencrack.jar`: 307 classes, 2,483 methods, 0 errors.
  - `raven_dump.jar`: 280 classes, 2,200 methods, 0 errors.
- The `raven_dump.jar` embedded in `ravencrack.jar` is byte-identical to
  `client/build/libs/raven_dump.jar`.
- The internal handler `keystrokesmod/tw/handlers/impl/PostInit.class` contains
  `isRenderEntityOutlines` and does not contain `shouldRenderOutline`.
- JNIC remapping:
  - 209 mapped classes present with their native names; 0 mapped semantic names left as class
    entries.
  - 13 `RegisterNatives` tables resolve 185 native methods; 0 missing.
  - `dev/jnic/adwSZn/JNICLoader` declares field `z` of type `Ljava/nio/ByteBuffer;`.
- Native overlay present in the final JAR:
  - `StringObfuscator` (`IIlllIll...class`): SHA-256
    `090316331235810c20a156d54df2b5f17782eb4d031d7c31edb6a43066630c2c`.
  - Inner class of `NativeBridge` (`IllIIlll...$llIll...class`): SHA-256
    `cc061f1b769be108d6c431a35ed580ebe79f70e4bb59136753b8211cb5dccee0`.
- Source counts: 280 `.java` files in the client, 234 in the loader.

## In-game test

Confirmed by the user on 2026-12-17: on Forge 1.8.9, the mod loaded, the world opened and the
client was used normally with the build from the original workspace.

## Scope

The automated verification is static and covers the build only. The in-game test was performed
manually by the user; native JNIC behavior beyond the path exercised by that test was not verified
by this build.
