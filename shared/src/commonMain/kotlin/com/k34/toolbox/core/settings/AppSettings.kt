package com.k34.toolbox.core.settings

import com.k34.toolbox.core.designsystem.K34ThemeMode
import kotlin.time.Instant

data class AppSettings(
    val theme: K34ThemeMode,
    val language: String,
    val dataFolderPath: String?,
    val calendarEnabled: Boolean,
    val notesEnabled: Boolean,
    val budgetsEnabled: Boolean,
    val expensesEnabled: Boolean,
    val lastBackupAt: Instant?,
    val firstDayOfWeek: String = "MONDAY",
    val companyName: String = "",
    val companyNif: String = "",
    val companyAddress: String = "",
    val budgetValidityDays: Int? = null,
    val defaultAttachmentMode: String = "copy",
    val companyLogoPath: String? = null,
)
