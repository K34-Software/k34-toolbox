# Licencias de terceros / Third-party licenses

K34 Toolbox se distribuye bajo Apache-2.0 (ver `LICENSE` y `NOTICE`). El
instalador incluye además los componentes siguientes, cada uno bajo su
propia licencia.

K34 Toolbox is distributed under Apache-2.0 (see `LICENSE` and `NOTICE`).
The installer also bundles the components below, each under its own license.

## Componentes que no son dependencias Maven

- **SQLite** (incluido en `org.xerial:sqlite-jdbc`): dominio público, https://sqlite.org/copyright.html
- **Runtime Java** (OpenJDK 21 recortado con jlink a los módulos que usa la app): GPLv2 con Classpath Exception; los avisos legales van dentro del instalador en `runtime/.../legal/`.
- **Feather Icons** (parte de los iconos de la interfaz): MIT, Copyright (c) 2013-2023 Cole Bemis. Texto en `licenses/feather-MIT.txt`.

## Dependencias Maven (runtimeClasspath de `:desktopApp`)

Generado con `./gradlew :desktopApp:updateThirdPartyLicenses` en la plataforma
donde se ejecuta (los artefactos nativos de Skiko varían por sistema operativo
y arquitectura; todos son Apache-2.0).

## Apache License 2.0

**1** **Group:** `com.aayushatharva.brotli4j` **Name:** `brotli4j` **Version:** `1.23.0` 
> - **POM License**: Apache License 2.0 - [https://www.apache.org/licenses/LICENSE-2.0](https://www.apache.org/licenses/LICENSE-2.0)

**2** **Group:** `com.aayushatharva.brotli4j` **Name:** `service` **Version:** `1.23.0` 
> - **POM License**: Apache License 2.0 - [https://www.apache.org/licenses/LICENSE-2.0](https://www.apache.org/licenses/LICENSE-2.0)

## Apache-2.0

**3** **Group:** `app.cash.sqldelight` **Name:** `async-extensions` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**4** **Group:** `app.cash.sqldelight` **Name:** `async-extensions-jvm` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**5** **Group:** `app.cash.sqldelight` **Name:** `coroutines-extensions-jvm` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**6** **Group:** `app.cash.sqldelight` **Name:** `jdbc-driver` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**7** **Group:** `app.cash.sqldelight` **Name:** `runtime` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**8** **Group:** `app.cash.sqldelight` **Name:** `runtime-jvm` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**9** **Group:** `app.cash.sqldelight` **Name:** `sqlite-driver` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/sqldelight/sqldelight/](https://github.com/sqldelight/sqldelight/)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**10** **Group:** `com.mikepenz` **Name:** `multiplatform-markdown-renderer` **Version:** `0.43.0` 
> - **POM Project URL**: [https://github.com/mikepenz/multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**11** **Group:** `com.mikepenz` **Name:** `multiplatform-markdown-renderer-jvm` **Version:** `0.43.0` 
> - **POM Project URL**: [https://github.com/mikepenz/multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**12** **Group:** `com.mikepenz` **Name:** `multiplatform-markdown-renderer-m3` **Version:** `0.43.0` 
> - **POM Project URL**: [https://github.com/mikepenz/multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**13** **Group:** `com.mikepenz` **Name:** `multiplatform-markdown-renderer-m3-jvm` **Version:** `0.43.0` 
> - **POM Project URL**: [https://github.com/mikepenz/multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**14** **Group:** `org.jetbrains.kotlin` **Name:** `kotlin-stdlib` **Version:** `2.4.10` 
> - **POM Project URL**: [https://kotlinlang.org/](https://kotlinlang.org/)
> - **POM License**: Apache-2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**15** **Group:** `org.jetbrains.kotlinx` **Name:** `atomicfu` **Version:** `0.28.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.atomicfu](https://github.com/Kotlin/kotlinx.atomicfu)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**16** **Group:** `org.jetbrains.kotlinx` **Name:** `atomicfu-jvm` **Version:** `0.28.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.atomicfu](https://github.com/Kotlin/kotlinx.atomicfu)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**17** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-collections-immutable` **Version:** `0.5.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.collections.immutable](https://github.com/Kotlin/kotlinx.collections.immutable)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**18** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-collections-immutable-jvm` **Version:** `0.5.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.collections.immutable](https://github.com/Kotlin/kotlinx.collections.immutable)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**19** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-coroutines-bom` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**20** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-coroutines-core` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**21** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-coroutines-core-jvm` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**22** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-coroutines-swing` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**23** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-datetime` **Version:** `0.8.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx-datetime](https://github.com/Kotlin/kotlinx-datetime)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**24** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-datetime-jvm` **Version:** `0.8.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx-datetime](https://github.com/Kotlin/kotlinx-datetime)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**25** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-serialization-bom` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**26** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-serialization-core` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**27** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-serialization-core-jvm` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**28** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-serialization-json` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**29** **Group:** `org.jetbrains.kotlinx` **Name:** `kotlinx-serialization-json-jvm` **Version:** `1.11.0` 
> - **POM Project URL**: [https://github.com/Kotlin/kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
> - **POM License**: Apache-2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

## GNU Lesser General Public License (LGPL), Version 2.1

**30** **Group:** `com.github.librepdf` **Name:** `openpdf` **Version:** `3.0.5` 
> - **POM License**: GNU Lesser General Public License (LGPL), Version 2.1 - [https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html](https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html)
> - **POM License**: Mozilla Public License Version 2.0 - [https://www.mozilla.org/en-US/MPL/2.0/](https://www.mozilla.org/en-US/MPL/2.0/)

## Mozilla Public License Version 2.0

**31** **Group:** `com.github.librepdf` **Name:** `openpdf` **Version:** `3.0.5` 
> - **POM License**: GNU Lesser General Public License (LGPL), Version 2.1 - [https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html](https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html)
> - **POM License**: Mozilla Public License Version 2.0 - [https://www.mozilla.org/en-US/MPL/2.0/](https://www.mozilla.org/en-US/MPL/2.0/)

## The Apache License, Version 2.0

**32** **Group:** `org.jetbrains.runtime` **Name:** `jbr-api` **Version:** `1.9.0` 
> - **POM Project URL**: [https://github.com/JetBrains/JetBrainsRuntimeApi](https://github.com/JetBrains/JetBrainsRuntimeApi)
> - **POM License**: The Apache License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0](https://www.apache.org/licenses/LICENSE-2.0)

**33** **Group:** `org.jetbrains.skiko` **Name:** `skiko` **Version:** `0.144.6` 
> - **POM Project URL**: [https://www.github.com/JetBrains/skiko](https://www.github.com/JetBrains/skiko)
> - **POM License**: The Apache License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**34** **Group:** `org.jetbrains.skiko` **Name:** `skiko-awt` **Version:** `0.144.6` 
> - **POM Project URL**: [https://www.github.com/JetBrains/skiko](https://www.github.com/JetBrains/skiko)
> - **POM License**: The Apache License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**35** **Group:** `org.jetbrains.skiko` **Name:** `skiko-awt-runtime-macos-arm64` **Version:** `0.144.6` 
> - **POM Project URL**: [https://www.github.com/JetBrains/skiko](https://www.github.com/JetBrains/skiko)
> - **POM License**: The Apache License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**36** **Group:** `org.jspecify` **Name:** `jspecify` **Version:** `1.0.0` 
> - **Manifest Project URL**: [https://jspecify.dev/docs/start-here](https://jspecify.dev/docs/start-here)
> - **POM Project URL**: [http://jspecify.org/](http://jspecify.org/)
> - **POM License**: The Apache License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

## The Apache Software License, Version 2.0

**37** **Group:** `androidx.annotation` **Name:** `annotation` **Version:** `1.9.1` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/annotation#1.9.1](https://developer.android.com/jetpack/androidx/releases/annotation#1.9.1)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**38** **Group:** `androidx.annotation` **Name:** `annotation-jvm` **Version:** `1.9.1` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/annotation#1.9.1](https://developer.android.com/jetpack/androidx/releases/annotation#1.9.1)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**39** **Group:** `androidx.arch.core` **Name:** `core-common` **Version:** `2.2.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/arch-core#2.2.0](https://developer.android.com/jetpack/androidx/releases/arch-core#2.2.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**40** **Group:** `androidx.collection` **Name:** `collection` **Version:** `1.5.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/collection#1.5.0](https://developer.android.com/jetpack/androidx/releases/collection#1.5.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**41** **Group:** `androidx.collection` **Name:** `collection-jvm` **Version:** `1.5.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/collection#1.5.0](https://developer.android.com/jetpack/androidx/releases/collection#1.5.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**42** **Group:** `androidx.compose.runtime` **Name:** `runtime` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**43** **Group:** `androidx.compose.runtime` **Name:** `runtime-annotation` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**44** **Group:** `androidx.compose.runtime` **Name:** `runtime-annotation-jvm` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**45** **Group:** `androidx.compose.runtime` **Name:** `runtime-desktop` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**46** **Group:** `androidx.compose.runtime` **Name:** `runtime-retain` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**47** **Group:** `androidx.compose.runtime` **Name:** `runtime-retain-desktop` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**48** **Group:** `androidx.compose.runtime` **Name:** `runtime-saveable` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**49** **Group:** `androidx.compose.runtime` **Name:** `runtime-saveable-desktop` **Version:** `1.11.2` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.11.2)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**50** **Group:** `androidx.graphics` **Name:** `graphics-shapes` **Version:** `1.1.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/graphics#1.1.0](https://developer.android.com/jetpack/androidx/releases/graphics#1.1.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**51** **Group:** `androidx.graphics` **Name:** `graphics-shapes-desktop` **Version:** `1.1.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/graphics#1.1.0](https://developer.android.com/jetpack/androidx/releases/graphics#1.1.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**52** **Group:** `androidx.lifecycle` **Name:** `lifecycle-common` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**53** **Group:** `androidx.lifecycle` **Name:** `lifecycle-common-jvm` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**54** **Group:** `androidx.lifecycle` **Name:** `lifecycle-runtime` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**55** **Group:** `androidx.lifecycle` **Name:** `lifecycle-runtime-compose` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**56** **Group:** `androidx.lifecycle` **Name:** `lifecycle-runtime-compose-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**57** **Group:** `androidx.lifecycle` **Name:** `lifecycle-runtime-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**58** **Group:** `androidx.lifecycle` **Name:** `lifecycle-viewmodel` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**59** **Group:** `androidx.lifecycle` **Name:** `lifecycle-viewmodel-compose` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**60** **Group:** `androidx.lifecycle` **Name:** `lifecycle-viewmodel-compose-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**61** **Group:** `androidx.lifecycle` **Name:** `lifecycle-viewmodel-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**62** **Group:** `androidx.lifecycle` **Name:** `lifecycle-viewmodel-savedstate` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**63** **Group:** `androidx.lifecycle` **Name:** `lifecycle-viewmodel-savedstate-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0-beta01)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**64** **Group:** `androidx.navigationevent` **Name:** `navigationevent` **Version:** `1.0.1` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/navigationevent#1.0.1](https://developer.android.com/jetpack/androidx/releases/navigationevent#1.0.1)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**65** **Group:** `androidx.navigationevent` **Name:** `navigationevent-desktop` **Version:** `1.0.1` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/navigationevent#1.0.1](https://developer.android.com/jetpack/androidx/releases/navigationevent#1.0.1)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**66** **Group:** `androidx.savedstate` **Name:** `savedstate` **Version:** `1.4.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0](https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**67** **Group:** `androidx.savedstate` **Name:** `savedstate-compose` **Version:** `1.4.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0](https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**68** **Group:** `androidx.savedstate` **Name:** `savedstate-compose-desktop` **Version:** `1.4.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0](https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**69** **Group:** `androidx.savedstate` **Name:** `savedstate-desktop` **Version:** `1.4.0` 
> - **POM Project URL**: [https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0](https://developer.android.com/jetpack/androidx/releases/savedstate#1.4.0)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**70** **Group:** `co.touchlab` **Name:** `stately-concurrency` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/touchlab/Stately](https://github.com/touchlab/Stately)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**71** **Group:** `co.touchlab` **Name:** `stately-concurrency-jvm` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/touchlab/Stately](https://github.com/touchlab/Stately)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**72** **Group:** `co.touchlab` **Name:** `stately-concurrent-collections` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/touchlab/Stately](https://github.com/touchlab/Stately)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**73** **Group:** `co.touchlab` **Name:** `stately-concurrent-collections-jvm` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/touchlab/Stately](https://github.com/touchlab/Stately)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**74** **Group:** `co.touchlab` **Name:** `stately-strict` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/touchlab/Stately](https://github.com/touchlab/Stately)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**75** **Group:** `co.touchlab` **Name:** `stately-strict-jvm` **Version:** `2.1.0` 
> - **POM Project URL**: [https://github.com/touchlab/Stately](https://github.com/touchlab/Stately)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**76** **Group:** `io.insert-koin` **Name:** `koin-compose` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**77** **Group:** `io.insert-koin` **Name:** `koin-compose-jvm` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**78** **Group:** `io.insert-koin` **Name:** `koin-compose-viewmodel` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**79** **Group:** `io.insert-koin` **Name:** `koin-compose-viewmodel-jvm` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**80** **Group:** `io.insert-koin` **Name:** `koin-core` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**81** **Group:** `io.insert-koin` **Name:** `koin-core-jvm` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**82** **Group:** `io.insert-koin` **Name:** `koin-core-viewmodel` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**83** **Group:** `io.insert-koin` **Name:** `koin-core-viewmodel-jvm` **Version:** `4.1.1` 
> - **POM Project URL**: [https://insert-koin.io/](https://insert-koin.io/)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**84** **Group:** `org.jetbrains` **Name:** `annotations` **Version:** `23.0.0` 
> - **POM Project URL**: [https://github.com/JetBrains/java-annotations](https://github.com/JetBrains/java-annotations)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**85** **Group:** `org.jetbrains` **Name:** `markdown` **Version:** `0.7.5` 
> - **POM Project URL**: [https://github.com/JetBrains/markdown](https://github.com/JetBrains/markdown)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**86** **Group:** `org.jetbrains` **Name:** `markdown-jvm` **Version:** `0.7.5` 
> - **POM Project URL**: [https://github.com/JetBrains/markdown](https://github.com/JetBrains/markdown)
> - **POM License**: The Apache Software License, Version 2.0 - [http://www.apache.org/licenses/LICENSE-2.0.txt](http://www.apache.org/licenses/LICENSE-2.0.txt)

**87** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-common` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**88** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-runtime` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**89** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-runtime-compose` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**90** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-runtime-compose-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**91** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-viewmodel` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**92** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-viewmodel-compose` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**93** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-viewmodel-compose-desktop` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**94** **Group:** `org.jetbrains.androidx.lifecycle` **Name:** `lifecycle-viewmodel-savedstate` **Version:** `2.11.0-beta01` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**95** **Group:** `org.jetbrains.androidx.savedstate` **Name:** `savedstate` **Version:** `1.3.6` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-jb](https://github.com/JetBrains/compose-jb)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**96** **Group:** `org.jetbrains.androidx.savedstate` **Name:** `savedstate-compose` **Version:** `1.3.6` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-jb](https://github.com/JetBrains/compose-jb)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**97** **Group:** `org.jetbrains.androidx.savedstate` **Name:** `savedstate-compose-desktop` **Version:** `1.3.6` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-jb](https://github.com/JetBrains/compose-jb)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**98** **Group:** `org.jetbrains.compose.animation` **Name:** `animation` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**99** **Group:** `org.jetbrains.compose.animation` **Name:** `animation-core` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**100** **Group:** `org.jetbrains.compose.animation` **Name:** `animation-core-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**101** **Group:** `org.jetbrains.compose.animation` **Name:** `animation-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**102** **Group:** `org.jetbrains.compose.components` **Name:** `components-resources` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**103** **Group:** `org.jetbrains.compose.components` **Name:** `components-resources-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**104** **Group:** `org.jetbrains.compose.desktop` **Name:** `desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**105** **Group:** `org.jetbrains.compose.desktop` **Name:** `desktop-jvm` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**106** **Group:** `org.jetbrains.compose.desktop` **Name:** `desktop-jvm-macos-arm64` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**107** **Group:** `org.jetbrains.compose.foundation` **Name:** `foundation` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**108** **Group:** `org.jetbrains.compose.foundation` **Name:** `foundation-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**109** **Group:** `org.jetbrains.compose.foundation` **Name:** `foundation-layout` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**110** **Group:** `org.jetbrains.compose.foundation` **Name:** `foundation-layout-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**111** **Group:** `org.jetbrains.compose.material` **Name:** `material` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**112** **Group:** `org.jetbrains.compose.material` **Name:** `material-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**113** **Group:** `org.jetbrains.compose.material` **Name:** `material-ripple` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**114** **Group:** `org.jetbrains.compose.material` **Name:** `material-ripple-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**115** **Group:** `org.jetbrains.compose.material3` **Name:** `material3` **Version:** `1.11.0-alpha07` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**116** **Group:** `org.jetbrains.compose.material3` **Name:** `material3-desktop` **Version:** `1.11.0-alpha07` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**117** **Group:** `org.jetbrains.compose.runtime` **Name:** `runtime` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**118** **Group:** `org.jetbrains.compose.runtime` **Name:** `runtime-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**119** **Group:** `org.jetbrains.compose.runtime` **Name:** `runtime-saveable` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**120** **Group:** `org.jetbrains.compose.runtime` **Name:** `runtime-saveable-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**121** **Group:** `org.jetbrains.compose.ui` **Name:** `ui` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**122** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-backhandler` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**123** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-backhandler-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**124** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**125** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-geometry` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**126** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-geometry-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**127** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-graphics` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**128** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-graphics-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**129** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-text` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**130** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-text-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**131** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-tooling-preview` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**132** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-tooling-preview-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**133** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-unit` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**134** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-unit-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**135** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-util` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**136** **Group:** `org.jetbrains.compose.ui` **Name:** `ui-util-desktop` **Version:** `1.11.1` 
> - **POM Project URL**: [https://github.com/JetBrains/compose-multiplatform](https://github.com/JetBrains/compose-multiplatform)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)

**137** **Group:** `org.xerial` **Name:** `sqlite-jdbc` **Version:** `3.50.3.0` 
> - **POM Project URL**: [https://github.com/xerial/sqlite-jdbc](https://github.com/xerial/sqlite-jdbc)
> - **POM License**: The Apache Software License, Version 2.0 - [https://www.apache.org/licenses/LICENSE-2.0.txt](https://www.apache.org/licenses/LICENSE-2.0.txt)
