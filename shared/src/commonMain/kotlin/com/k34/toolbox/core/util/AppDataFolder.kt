package com.k34.toolbox.core.util

/// Ruta de la carpeta fija de datos de la app (BD y adjuntos). En escritorio:
/// ~/.k34toolbox, o %APPDATA%\.k34toolbox en Windows. Se crea si no existe.
expect fun appDataFolderPath(): String
