package com.k34.toolbox.core.db

import app.cash.sqldelight.db.SqlDriver

/// Envoltorio de la base de datos de la app. Los repositorios leen siempre
/// [k34Database] en el momento de cada consulta (nunca lo guardan en un campo),
/// así que tras [reopen] pasan a usar la conexión nueva sin recrearlos. Lo
/// necesita la restauración de copias: hay que cerrar el driver antes de
/// sustituir el archivo .db y abrirlo de nuevo después.
class Database private constructor(
    private val openDriver: () -> SqlDriver,
    private val reopenSupported: Boolean,
) {
    /// [openDriver] abre (y migra si hace falta) la BD cada vez que se llama.
    constructor(openDriver: () -> SqlDriver) : this(openDriver, reopenSupported = true)

    /// Para tests y usos con un driver ya abierto: [reopen] no está soportado.
    constructor(driver: SqlDriver) : this({ driver }, reopenSupported = false)

    private var driver: SqlDriver = openDriver()

    var k34Database: K34ToolboxDatabase = K34ToolboxDatabase(driver)
        private set

    /// Driver activo, para operaciones que no expone SQLDelight
    /// (PRAGMA user_version, VACUUM INTO).
    val sqlDriver: SqlDriver get() = driver

    fun close() {
        driver.close()
    }

    fun reopen() {
        check(reopenSupported) { "Esta instancia de Database no puede reabrirse" }
        driver = openDriver()
        k34Database = K34ToolboxDatabase(driver)
    }
}

expect fun createDatabase(): Database
