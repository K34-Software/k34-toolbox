package com.k34.toolbox.core.util

import java.io.File

/// Carpeta fija de datos de la app: aquí viven SIEMPRE la base de datos y los
/// adjuntos copiados, sea cual sea la carpeta que el usuario elija para PDF y
/// copias de seguridad. macOS/Linux: ~/.k34toolbox. Windows: %APPDATA%\.k34toolbox.
fun appDataFolder(): File {
    val userHome = System.getProperty("user.home")
    val isWindows = System.getProperty("os.name").lowercase().contains("win")
    val base = if (isWindows) System.getenv("APPDATA") ?: userHome else userHome
    return File(base, ".k34toolbox").also { it.mkdirs() }
}

actual fun appDataFolderPath(): String = appDataFolder().absolutePath
