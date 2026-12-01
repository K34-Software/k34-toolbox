package com.k34.toolbox.core.settings

import com.k34.toolbox.core.db.App_settings
import com.k34.toolbox.core.db.Database
import com.k34.toolbox.core.designsystem.K34ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.time.Instant

class AppSettingsRepositoryImpl(private val database: Database) : AppSettingsRepository {
    private val _settingsUpdates = MutableSharedFlow<AppSettings>(replay = 1)

    override fun observeSettings(): Flow<AppSettings> =
        flow {
            val dbSettings = database.k34Database.appSettingsQueries
                .selectSettings()
                .executeAsOne()
            emit(mapToAppSettings(dbSettings))
            emitAll(_settingsUpdates)
        }
            .flowOn(Dispatchers.IO)

    private fun mapToAppSettings(dbSettings: App_settings): AppSettings =
        AppSettings(
            // Sin distinguir mayúsculas: tolera valores antiguos ("system").
            theme = K34ThemeMode.entries.firstOrNull { it.name.equals(dbSettings.theme, ignoreCase = true) }
                ?: K34ThemeMode.SYSTEM,
            language = dbSettings.language,
            dataFolderPath = dbSettings.data_folder_path,
            calendarEnabled = dbSettings.calendar_enabled != 0L,
            notesEnabled = dbSettings.notes_enabled != 0L,
            budgetsEnabled = dbSettings.budgets_enabled != 0L,
            expensesEnabled = dbSettings.expenses_enabled != 0L,
            lastBackupAt = dbSettings.last_backup_at?.let { millis ->
                Instant.fromEpochMilliseconds(millis)
            },
            firstDayOfWeek = dbSettings.first_day_of_week ?: "MONDAY",
            companyName = dbSettings.company_name,
            companyNif = dbSettings.company_nif,
            companyAddress = dbSettings.company_address,
            budgetValidityDays = dbSettings.budget_validity_days?.toInt(),
            defaultAttachmentMode = dbSettings.default_attachment_mode,
            companyLogoPath = dbSettings.company_logo_path,
        )

    override suspend fun updateTheme(theme: K34ThemeMode) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateTheme(theme.name)
            emitCurrentSettings()
        }
    }

    override suspend fun updateLanguage(language: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateLanguage(language)
            emitCurrentSettings()
        }
    }

    override suspend fun updateDataFolderPath(path: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateDataFolderPath(path)
            emitCurrentSettings()
        }
    }

    override suspend fun updateModulesEnabled(
        calendarEnabled: Boolean,
        notesEnabled: Boolean,
        budgetsEnabled: Boolean,
        expensesEnabled: Boolean,
    ) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateModulesEnabled(
                calendar_enabled = if (calendarEnabled) 1 else 0,
                notes_enabled = if (notesEnabled) 1 else 0,
                budgets_enabled = if (budgetsEnabled) 1 else 0,
                expenses_enabled = if (expensesEnabled) 1 else 0,
            )
            emitCurrentSettings()
        }
    }

    override suspend fun updateLastBackupAt(instant: Instant) {
        withContext(Dispatchers.IO) {
            val millis = instant.toEpochMilliseconds()
            database.k34Database.appSettingsQueries.updateLastBackupAt(millis)
            emitCurrentSettings()
        }
    }

    override suspend fun updateFirstDayOfWeek(dayOfWeek: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateFirstDayOfWeek(dayOfWeek)
            emitCurrentSettings()
        }
    }

    override suspend fun updateCompanyInfo(name: String, nif: String, address: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateCompanyInfo(name, nif, address)
            emitCurrentSettings()
        }
    }

    override suspend fun updateBudgetValidityDays(days: Int?) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateBudgetValidityDays(days?.toLong())
            emitCurrentSettings()
        }
    }

    override suspend fun updateDefaultAttachmentMode(mode: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateDefaultAttachmentMode(mode)
            emitCurrentSettings()
        }
    }

    override suspend fun updateCompanyLogoPath(path: String?) {
        withContext(Dispatchers.IO) {
            database.k34Database.appSettingsQueries.updateCompanyLogoPath(path)
            emitCurrentSettings()
        }
    }

    private fun emitCurrentSettings() {
        val dbSettings = database.k34Database.appSettingsQueries
            .selectSettings()
            .executeAsOne()
        _settingsUpdates.tryEmit(mapToAppSettings(dbSettings))
    }
}
