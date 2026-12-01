package com.k34.toolbox.core.db

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.k34.toolbox.core.util.appDataFolder
import java.io.File
import java.util.Properties

actual fun createDatabase(): Database {
    val dbFile = File(appDataFolder(), DATABASE_FILE_NAME)
    return Database { openDriver(dbFile) }
}

const val DATABASE_FILE_NAME = "k34toolbox.db"

/// Una BD que esta versión de la app no puede abrir sin riesgo de dañarla.
class IncompatibleDatabaseException(val reason: Reason, val dbFile: File) :
    IllegalStateException("${reason.name}: ${dbFile.absolutePath}") {
    enum class Reason {
        /// user_version posterior al de la app: la creó una versión más nueva.
        NEWER_SCHEMA,

        /// Tiene tablas pero user_version = 0: BD de desarrollo anterior a la
        /// 1.0.0, cuando aún no había migraciones. No se intenta rescatar.
        PRE_RELEASE_SCHEMA,
    }
}

/// Abre el driver sobre [dbFile] y deja el esquema al día según PRAGMA user_version:
///  - BD nueva (o vacía) -> crea el esquema y fija user_version = Schema.version.
///  - user_version < actual -> Schema.migrate() (archivos .sqm) y lo actualiza.
///  - user_version > actual -> IncompatibleDatabaseException(NEWER_SCHEMA).
///  - user_version = 0 con tablas -> IncompatibleDatabaseException(PRE_RELEASE_SCHEMA).
/// Se llama al arrancar y cada vez que Database.reopen() reabre la BD.
internal fun openDriver(dbFile: File): JdbcSqliteDriver {
    // JdbcSqliteDriver abre una conexión JDBC nueva por cada hilo (ThreadedConnectionManager) y
    // la cierra tras cada query fuera de una transacción. Un PRAGMA ejecutado una sola vez en la
    // conexión inicial no se propaga a esas conexiones posteriores, así que hay que pasarlo como
    // propiedad de conexión JDBC para que se aplique en cada conexión física que el driver abra.
    val properties = Properties().apply {
        setProperty("foreign_keys", "true")
    }
    val driver = JdbcSqliteDriver(url = "jdbc:sqlite:${dbFile.absolutePath}", properties = properties)
    val schema = K34ToolboxDatabase.Schema
    try {
        val current = driver.userVersion()
        when {
            current == 0L && !driver.hasTables() -> {
                schema.create(driver)
                driver.setUserVersion(schema.version)
            }
            current == 0L -> throw IncompatibleDatabaseException(IncompatibleDatabaseException.Reason.PRE_RELEASE_SCHEMA, dbFile)
            current > schema.version -> throw IncompatibleDatabaseException(IncompatibleDatabaseException.Reason.NEWER_SCHEMA, dbFile)
            current < schema.version -> {
                schema.migrate(driver, current, schema.version)
                driver.setUserVersion(schema.version)
            }
        }
    } catch (e: Exception) {
        driver.close()
        throw e
    }
    return driver
}

private fun JdbcSqliteDriver.userVersion(): Long =
    executeQuery(null, "PRAGMA user_version", { cursor ->
        QueryResult.Value(if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L)
    }, 0).value

private fun JdbcSqliteDriver.setUserVersion(version: Long) {
    execute(null, "PRAGMA user_version = $version", 0)
}

private fun JdbcSqliteDriver.hasTables(): Boolean =
    executeQuery(null, "SELECT count(*) FROM sqlite_master WHERE type = 'table'", { cursor ->
        QueryResult.Value(cursor.next().value && (cursor.getLong(0) ?: 0L) > 0L)
    }, 0).value
