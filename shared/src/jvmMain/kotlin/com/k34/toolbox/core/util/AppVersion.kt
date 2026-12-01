package com.k34.toolbox.core.util

/// Se lee del atributo Implementation-Version del manifest del jar de este
/// modulo (shared-jvm.jar), fijado en shared/build.gradle.kts desde
/// gradle/libs.versions.toml (appVersion) -- asi coincide siempre con el
/// packageVersion del instalador de escritorio sin copiar el numero a mano.
/// Cae a "dev" si se ejecuta sin pasar por el jar empaquetado (por ejemplo,
/// lanzado directamente desde el IDE sin pasar por :desktopApp:run).
actual val appVersion: String =
    object {}.javaClass.`package`?.implementationVersion ?: "dev"
