package com.k34.toolbox.core.settings

import com.k34.toolbox.core.designsystem.K34ThemeMode
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun updateTheme(theme: K34ThemeMode)
    suspend fun updateLanguage(language: String)
    suspend fun updateDataFolderPath(path: String)
    suspend fun updateModulesEnabled(
        calendarEnabled: Boolean,
        notesEnabled: Boolean,
        budgetsEnabled: Boolean,
        expensesEnabled: Boolean,
    )
    suspend fun updateLastBackupAt(instant: Instant)
    suspend fun updateFirstDayOfWeek(dayOfWeek: String)
    suspend fun updateCompanyInfo(name: String, nif: String, address: String)
    suspend fun updateBudgetValidityDays(days: Int?)
    suspend fun updateDefaultAttachmentMode(mode: String)
    suspend fun updateCompanyLogoPath(path: String?)
}
