# Native-compatibility overlay

The JNIC native library (`dev/jnic/lib/0406b264-6bdc-49b0-8f6a-68b3a44c3e8d.dat`)
was compiled against the original obfuscated loader classes, not against the
deobfuscated baseline used to reconstruct `src/main/java`.

During startup, native `ModuleSumoFences.downloadUpdate(...)` looks up a static
field on the original `StringObfuscator` class:

```
lllllIIIIlIllIIIllIIllllllIlllIIIlllllIIIIlIIlIIIllIIlIIllIIlllllIIIIIlIlIIIIIlllllIllllIlIlllIIIlIlIIIlIIlllIllIIllIIIIlllIIllIlIllIlIlIlIIIIIIlIIlIIlIIIlIIllIIlIlIIIIlIlIllIIIIllllIlllIIlIIllIIIlIIl
```

The reconstructed `StringObfuscator` (from the deobfuscated `loader_final.jar`)
only has the Java-visible `random` field and 4 methods, so the JNI lookup throws
`NoSuchFieldError` and Forge aborts during coremod discovery.

The original `StringObfuscator` also calls a self-contained inner `Thread`
helper of `NativeBridge` to derive string-decryption keys from its own caller
stack (`StringObfuscator` class/method names). The reconstructed source omitted
that inner class too.

To keep the native loader working without inventing any behavior, the build
overlays these two class files from the original packaged loader
(`ravencrack.jar`, SHA-256 `304284a92f96f12fb518b96a3a7fcda55f039d543a361b8c7671178e97fa3e5e`)
after `NativeNameRemapper` has remapped the rest of the jar:

| File | Original jar entry | Size | SHA-256 |
| --- | --- | ---: | --- |
| `StringObfuscator.jnic.class` | `IIlllIll…lII.class` (`StringObfuscator`) | 118,546 | `090316331235810c20a156d54df2b5f17782eb4d031d7c31edb6a43066630c2c` |
| `NativeBridgeInner.jnic.class` | `IllIIlll…$llIll…class` (`NativeBridge` inner helper) | 3,465 | `cc061f1b769be108d6c431a35ed580ebe79f70e4bb59136753b8211cb5dccee0` |

The outer `NativeBridge` class already matches the original structure (46
fields, 38 methods), so it is not overlaid.

These files are binary only because CFR cannot decompile the obfuscated
control flow of the original class into compilable Java; the readable
Java-visible subset remains in `src/main/java/StringObfuscator.java`. The
Gradle task `remapNativeNames` (in `build.gradle.kts`) replaces the remapped
`StringObfuscator` entry and adds the inner class entry, failing the build if
the target is missing.
