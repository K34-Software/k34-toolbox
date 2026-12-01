package com.k34.toolbox.core.util

/// Version de la app para mostrar en Ajustes > Acerca de. Cada plataforma la
/// expone a su manera (ver AppVersion.kt en jvmMain) para no duplicar a mano
/// el numero que ya vive en gradle/libs.versions.toml (appVersion).
expect val appVersion: String
