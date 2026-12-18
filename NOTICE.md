# Provenance and licenses

## Raven b4 code (static reconstruction)

This repository contains a static reconstruction, for study, of the Raven b4 loader and client for
Minecraft 1.8.9 (Forge). The material is derived from a proprietary product and is not the official
project, nor is it affiliated with or endorsed by the original authors.

No license is granted for the reconstructed Raven code, for the `.class` files in
`loader/native-overlay/`, for the JNIC native payload `.dat`, for `ravenhook.dll`, for the capes, or
for any other assets derived from the original product. Such materials remain subject to the
original rights holders and are provided for inspection and study only, without warranty of any
kind, express or implied.

The binary files derived from the original Raven product included in this repository are:

- `loader/native-overlay/StringObfuscator.jnic.class` (118,546 bytes)
- `loader/native-overlay/NativeBridgeInner.jnic.class` (3,465 bytes)
- `loader/src/main/resources/dev/jnic/lib/0406b264-6bdc-49b0-8f6a-68b3a44c3e8d.dat` (3,691,115 bytes)
- `loader/src/main/resources/ravenhook.dll` (207,872 bytes)
- `loader/src/main/resources/assets/keystrokesmod/textures/capes/*.png`

## NanoHTTPD

`loader/src/main/java/fi/iki/elonen/NanoHTTPD.java` contains NanoHTTPD, a third-party library
distributed under the BSD 3-Clause license:

```text
Copyright (c) 2012-2013 by Paul S. Hawke, 2001,2005-2013 by Jarno Elonen, 2010 by Konstantinos Togias
All rights reserved.

Redistribution and use in source and binary forms, with or without modification, are permitted
provided that the following conditions are met:

* Redistributions of source code must retain the above copyright notice, this list of
  conditions and the following disclaimer.

* Redistributions in binary form must reproduce the above copyright notice, this list of
  conditions and the following disclaimer in the documentation and/or other materials provided
  with the distribution.

* Neither the name of the NanoHttpd organization nor the names of its contributors may be used
  to endorse or promote products derived from this software without specific prior written
  permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR
IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND
FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR
CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY
WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```

## Build and runtime dependencies

Minecraft 1.8.9, Minecraft Forge, MCP mappings, Fabric/Architectury Loom, `architectury-pack200`,
ASM, Log4j, Gson and the other libraries from the Forge/Minecraft ecosystem are not redistributed
in this repository; they are fetched by Gradle/Loom from their upstream repositories and remain
under their own licenses. The Gradle Wrapper in `gradle/wrapper/gradle-wrapper.jar` belongs to the
Gradle project (Apache License 2.0).

## Credits

**reconstructed by reversed -- https://discord.gg/gGP5ASQjVC**

We extend our sincere gratitude to PlutoSolutions for developing the crack. He will always be
regarded as a legend in the community, even after his departure from it, and we are grateful for
every crack he has produced. A legend!
