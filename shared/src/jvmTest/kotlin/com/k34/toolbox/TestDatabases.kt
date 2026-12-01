package com.k34.toolbox

import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.openDriver
import java.io.File
import java.nio.file.Files

/// Carpeta de datos temporal con una BD real en archivo (no :memory:), abierta
/// con el mismo openDriver() que usa la app, para que Database.reopen() funcione.
class TestDataFolder {
    val dir: File = Files.createTempDirectory("k34toolbox_test_").toFile().also { it.deleteOnExit() }
    val dbFile = File(dir, "k34toolbox.db")
    val database = Database { openDriver(dbFile) }

    fun cleanup() {
        runCatching { database.close() }
        dir.deleteRecursively()
    }
}
