package com.k34.toolbox.core.startup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.db.DATABASE_FILE_NAME
import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.db.IncompatibleDatabaseException
import com.k34.toolbox.core.di.getAppModule
import com.k34.toolbox.core.util.appDataFolder
import org.koin.core.context.GlobalContext
import java.io.File

/// Por qué no se ha podido arrancar. La app nunca se cierra en silencio: con
/// cualquiera de los dos casos se abre una ventana que lo explica.
sealed interface StartupError {
    /// La BD existe pero esta versión no puede abrirla (más nueva o pre-1.0).
    data class Incompatible(val error: IncompatibleDatabaseException) : StartupError

    /// Cualquier otro fallo al abrir la BD (archivo dañado, bloqueado, sin
    /// permisos, migración fallida...).
    data class Unexpected(val error: Throwable, val dbFile: File) : StartupError
}

/// Arranca Koin y abre (y migra) la BD antes de pintar nada. Devuelve el error
/// si no se ha podido, para explicárselo al usuario en una ventana.
fun startApp(): StartupError? = openDatabaseSafely(File(appDataFolder(), DATABASE_FILE_NAME)) {
    if (GlobalContext.getOrNull() == null) GlobalContext.startKoin { modules(getAppModule()) }
    GlobalContext.get().get<Database>()
}

/// Ejecuta [open] y clasifica cualquier fallo. Koin envuelve las excepciones
/// de las definiciones en InstanceCreationException, así que la causa real
/// se busca en toda la cadena de causas, no solo en la excepción de fuera.
internal fun openDatabaseSafely(dbFile: File, open: () -> Unit): StartupError? = try {
    open()
    null
} catch (e: Exception) {
    classifyStartupError(e, dbFile)
}

internal fun classifyStartupError(error: Throwable, dbFile: File): StartupError {
    error.causeChain()
        .filterIsInstance<IncompatibleDatabaseException>()
        .firstOrNull()
        ?.let { return StartupError.Incompatible(it) }
    // También a la salida de errores, para diagnosticarlo si se lanza desde un terminal.
    error.printStackTrace()
    return StartupError.Unexpected(error, dbFile)
}

private fun Throwable.causeChain(): Sequence<Throwable> =
    generateSequence(this) { current -> current.cause?.takeIf { it !== current } }

@Composable
fun StartupErrorScreen(error: StartupError) {
    // Se muestra en los dos idiomas: el idioma elegido está dentro de la propia BD
    // que no se ha podido abrir.
    val message = when (error) {
        is StartupError.Incompatible -> {
            val (es, en) = when (error.error.reason) {
                IncompatibleDatabaseException.Reason.NEWER_SCHEMA ->
                    "Tus datos se guardaron con una versión más reciente de K34 Toolbox. Instala la última versión para abrirlos. No se ha modificado nada." to
                        "Your data was saved with a newer version of K34 Toolbox. Install the latest version to open it. Nothing was changed."
                IncompatibleDatabaseException.Reason.PRE_RELEASE_SCHEMA ->
                    "La base de datos es de una versión de prueba anterior a la 1.0 y no se puede abrir. Muévela a otro sitio o bórrala para empezar de cero, o restaura una copia de seguridad. No se ha modificado nada." to
                        "The database comes from a pre-1.0 test version and cannot be opened. Move or delete it to start fresh, or restore a backup. Nothing was changed."
            }
            StartupMessage(
                title = "No se pueden abrir tus datos / Your data cannot be opened",
                es = es,
                en = en,
                path = error.error.dbFile.absolutePath,
                detail = null,
            )
        }
        is StartupError.Unexpected -> StartupMessage(
            title = "K34 Toolbox no ha podido arrancar / K34 Toolbox could not start",
            es = "No se ha podido abrir la base de datos. Comprueba que no haya otra ventana de K34 Toolbox abierta y que la carpeta se pueda escribir. Si el archivo está dañado, restaura una copia de seguridad o muévelo a otro sitio para empezar de cero. No se ha borrado nada.",
            en = "The database could not be opened. Make sure no other K34 Toolbox window is open and that the folder is writable. If the file is damaged, restore a backup or move it elsewhere to start fresh. Nothing was deleted.",
            path = error.dbFile.absolutePath,
            detail = error.error.causeChain().last().let { "${it::class.simpleName}: ${it.message.orEmpty()}" },
        )
    }
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(message.title, fontWeight = FontWeight.Bold)
                Text(message.es)
                Text(message.en)
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(message.path, style = MaterialTheme.typography.bodySmall)
                        message.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}

private data class StartupMessage(
    val title: String,
    val es: String,
    val en: String,
    val path: String,
    val detail: String?,
)
