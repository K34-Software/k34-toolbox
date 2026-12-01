package com.k34.toolbox

import com.k34.toolbox.core.backup.BackupManager
import com.k34.toolbox.core.db.IncompatibleDatabaseException
import com.k34.toolbox.core.db.K34ToolboxDatabase
import com.k34.toolbox.core.db.openDriver
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/// [B-3]: la BD nace con user_version = Schema.version y se rechazan las que
/// esta versión no puede abrir sin dañarlas.
class SchemaVersionTest {
    private val dir: File = Files.createTempDirectory("k34toolbox_schema_").toFile()

    @AfterTest
    fun tearDown() { dir.deleteRecursively() }

    @Test
    fun `new database is created with the current user_version`() {
        val dbFile = File(dir, "nueva.db")
        openDriver(dbFile).close()
        assertEquals(K34ToolboxDatabase.Schema.version, BackupManager.readUserVersion(dbFile))
        // Reabrir una BD al día no cambia nada ni falla.
        openDriver(dbFile).close()
        assertEquals(K34ToolboxDatabase.Schema.version, BackupManager.readUserVersion(dbFile))
    }

    @Test
    fun `database with a newer user_version is rejected untouched`() {
        val dbFile = File(dir, "futura.db")
        openDriver(dbFile).close()
        BackupManager.writeUserVersion(dbFile, K34ToolboxDatabase.Schema.version + 1)
        val before = dbFile.readBytes()

        val e = assertFailsWith<IncompatibleDatabaseException> { openDriver(dbFile) }

        assertEquals(IncompatibleDatabaseException.Reason.NEWER_SCHEMA, e.reason)
        assertEquals(before.toList(), dbFile.readBytes().toList())
    }

    @Test
    fun `pre release database without user_version is rejected`() {
        val dbFile = File(dir, "antigua.db")
        DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}").use {
            it.createStatement().execute("CREATE TABLE event (id INTEGER PRIMARY KEY)")
        }

        val e = assertFailsWith<IncompatibleDatabaseException> { openDriver(dbFile) }

        assertEquals(IncompatibleDatabaseException.Reason.PRE_RELEASE_SCHEMA, e.reason)
    }

    @Test
    fun `empty existing file is initialised`() {
        val dbFile = File(dir, "vacia.db").apply { createNewFile() }
        openDriver(dbFile).close()
        assertEquals(K34ToolboxDatabase.Schema.version, BackupManager.readUserVersion(dbFile))
    }
}
