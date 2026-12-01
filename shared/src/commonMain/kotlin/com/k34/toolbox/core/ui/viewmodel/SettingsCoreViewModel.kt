package com.k34.toolbox.core.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k34.toolbox.core.backup.BackupException
import com.k34.toolbox.core.backup.BackupFailure
import com.k34.toolbox.core.backup.BackupManager
import com.k34.toolbox.core.designsystem.K34ThemeMode
import com.k34.toolbox.core.settings.AppSettings
import com.k34.toolbox.core.settings.AppSettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock

/// ViewModel de la pantalla de Configuración global (AppSettings): tema, idioma,
/// carpeta de datos, módulos activos, primer día de la semana y copia de seguridad.
/// Distinto de SettingsCalendar.kt (que ajusta solo categorías/primer día del
/// Calendario e inyecta el repositorio directo); esta pantalla es la de nivel app,
/// con su propio ViewModel como el resto de módulos (Calendar/Notes).
class SettingsCoreViewModel(
    private val repository: AppSettingsRepository,
    private val backupManager: BackupManager,
) : ViewModel() {
    val settings: StateFlow<AppSettings?> = repository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Señal para un indicador de "Guardando…" en la UI: true mientras haya al menos
    // una escritura en vuelo (mismo patrón que Calendar/NotesViewModel).
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    private var pendingSaves = 0

    private fun launchSaving(block: suspend () -> Unit): Job {
        return viewModelScope.launch {
            pendingSaves++
            _isSaving.value = true
            try {
                block()
            } finally {
                pendingSaves--
                if (pendingSaves <= 0) {
                    pendingSaves = 0
                    _isSaving.value = false
                }
            }
        }
    }

    fun updateTheme(theme: K34ThemeMode) {
        launchSaving { repository.updateTheme(theme) }
    }

    fun updateLanguage(language: String) {
        launchSaving { repository.updateLanguage(language) }
    }

    fun updateFirstDayOfWeek(dayOfWeek: String) {
        launchSaving { repository.updateFirstDayOfWeek(dayOfWeek) }
    }

    fun updateCompanyInfo(name: String, nif: String, address: String) {
        launchSaving { repository.updateCompanyInfo(name, nif, address) }
    }

    fun updateBudgetValidityDays(days: Int?) {
        launchSaving { repository.updateBudgetValidityDays(days) }
    }

    fun updateDefaultAttachmentMode(mode: String) {
        launchSaving { repository.updateDefaultAttachmentMode(mode) }
    }

    // Copia el logo elegido a una ruta fija (logo.<ext>) dentro de la carpeta de
    // datos, sobrescribiendo el anterior si lo había — así el PDF de presupuestos
    // (BudgetPdfGenerator) no depende de que el archivo original elegido por el
    // usuario siga existiendo en su ubicación de origen.
    fun uploadCompanyLogo(sourcePath: String) {
        val folder = settings.value?.dataFolderPath ?: return
        launchSaving {
            val sourceFile = java.io.File(sourcePath)
            val brandingFolder = java.io.File(folder, "branding").apply { mkdirs() }
            val destFile = java.io.File(brandingFolder, "logo.${sourceFile.extension}")
            sourceFile.copyTo(destFile, overwrite = true)
            repository.updateCompanyLogoPath(destFile.absolutePath)
        }
    }

    fun removeCompanyLogo() {
        launchSaving {
            settings.value?.companyLogoPath?.let { java.io.File(it).delete() }
            repository.updateCompanyLogoPath(null)
        }
    }

    fun updateModulesEnabled(
        calendarEnabled: Boolean,
        notesEnabled: Boolean,
        budgetsEnabled: Boolean,
        expensesEnabled: Boolean,
    ) {
        launchSaving {
            repository.updateModulesEnabled(calendarEnabled, notesEnabled, budgetsEnabled, expensesEnabled)
        }
    }

    // Backup manual: empaqueta BD + adjuntos en el .zip elegido por el usuario
    // (ver BackupSection/FileDialog.SAVE) y registra la fecha en lastBackupAt.
    /// Devuelve null si la copia se creó, o el motivo del fallo para que la UI
    /// muestre un mensaje localizado (nunca lanza: un fallo no debe tirar la app).
    suspend fun createBackupNow(destination: String): BackupFailure? = runBackupOperation {
        backupManager.createBackup(destination)
        repository.updateLastBackupAt(Clock.System.now())
    }

    // Restaura una copia previa (ver BackupManager.restoreBackup: valida, guarda
    // .bak de lo actual, sustituye y reabre la BD). Las pantallas ya abiertas no
    // se recargan solas, por eso la UI pide reiniciar la app al terminar.
    suspend fun restoreBackup(path: String): BackupFailure? = runBackupOperation {
        backupManager.restoreBackup(path)
    }

    private suspend fun runBackupOperation(block: suspend () -> Unit): BackupFailure? {
        var failure: BackupFailure? = null
        launchSaving {
            failure = try {
                block()
                null
            } catch (e: BackupException) {
                e.failure
            } catch (e: Exception) {
                BackupFailure.RESTORE_FAILED
            }
        }.join()
        return failure
    }
}
