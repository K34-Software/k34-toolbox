package com.k34.toolbox

import com.k34.toolbox.core.backup.BackupManager
import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.IncompatibleDatabaseException
import com.k34.toolbox.core.db.K34ToolboxDatabase
import com.k34.toolbox.core.db.openDriver
import com.k34.toolbox.core.startup.StartupError
import com.k34.toolbox.core.startup.openDatabaseSafely
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/// La app nunca debe cerrarse en silencio al arrancar. Se abre la BD a través de
/// Koin, como hace startApp(), porque Koin envuelve las excepciones de sus
/// definiciones en InstanceCreationException (era la causa del cierre mudo).
class StartupErrorTest {
    private val dir: File = Files.createTempDirectory("k34toolbox_startup_").toFile()

    @AfterTest
    fun tearDown() { dir.deleteRecursively() }

    private fun openThroughKoin(dbFile: File): StartupError? = openDatabaseSafely(dbFile) {
        val koin = koinApplication { modules(module { single { Database { openDriver(dbFile) } } }) }.koin
        try {
            koin.get<Database>().close()
        } finally {
            koin.close()
        }
    }

    @Test
    fun `current database opens without error`() {
        assertNull(openThroughKoin(File(dir, "ok.db")))
    }

    @Test
    fun `newer database is reported as incompatible through koin`() {
        val dbFile = File(dir, "futura.db")
        openDriver(dbFile).close()
        BackupManager.writeUserVersion(dbFile, K34ToolboxDatabase.Schema.version + 1)

        val error = assertIs<StartupError.Incompatible>(openThroughKoin(dbFile))
        assertEquals(IncompatibleDatabaseException.Reason.NEWER_SCHEMA, error.error.reason)
    }

    @Test
    fun `pre release database is reported as incompatible through koin`() {
        val dbFile = File(dir, "antigua.db")
        DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}").use {
            it.createStatement().execute("CREATE TABLE event (id INTEGER PRIMARY KEY)")
        }

        val error = assertIs<StartupError.Incompatible>(openThroughKoin(dbFile))
        assertEquals(IncompatibleDatabaseException.Reason.PRE_RELEASE_SCHEMA, error.error.reason)
    }

    @Test
    fun `damaged file is reported instead of crashing`() {
        val dbFile = File(dir, "danada.db").apply { writeText("esto no es una base de datos SQLite ".repeat(200)) }
        val before = dbFile.readBytes()

        val error = assertIs<StartupError.Unexpected>(openThroughKoin(dbFile))
        assertEquals(dbFile, error.dbFile)
        assertEquals(before.toList(), dbFile.readBytes().toList())
    }
}
