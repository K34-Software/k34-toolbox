package com.k34.toolbox.core.ui.i18n

import com.k34.toolbox.core.util.dayOfWeekName
import java.time.DayOfWeek
import androidx.compose.runtime.Composable
import com.k34.toolbox.core.backup.BackupFailure
import com.k34.toolbox.core.i18n.AppLanguage
import com.k34.toolbox.core.i18n.LocalAppLanguage

data class SettingsStrings(
    val appBarTitle: String,
    val loadingMessage: String,
    val themeSectionTitle: String,
    val themeLight: String,
    val themeDark: String,
    val themeSystem: String,
    val languageSectionTitle: String,
    val languageEs: String,
    val languageEn: String,
    val firstDaySectionTitle: String,
    val firstDayMonday: String,
    val firstDaySunday: String,
    val modulesSectionTitle: String,
    val moduleCalendar: String,
    val moduleNotes: String,
    val moduleBudgets: String,
    val moduleExpenses: String,
    val dataFolderSectionTitle: String,
    val dataFolderDefault: String,
    val dataFolderExplanation: String,
    val companySectionTitle: String,
    val companyNamePlaceholder: String,
    val companyNifPlaceholder: String,
    val companyAddressPlaceholder: String,
    val companyValidityPlaceholder: String,
    val companySaveButton: String,
    val companyLogoUploadButton: String,
    val companyLogoChangeButton: String,
    val companyLogoRemoveButton: String,
    val companyLogoFileDialogTitle: String,
    val companyLogoPreviewContentDescription: String,
    val attachmentModeSectionTitle: String,
    val attachmentModeCopy: String,
    val attachmentModeLink: String,
    val backupSectionTitle: String,
    val backupLastLabel: (date: String) -> String,
    val backupNone: String,
    val backupCreateButton: String,
    val backupCreateFileDialogTitle: String,
    val backupCreateSuccessMessage: String,
    val backupRestoreButton: String,
    val backupRestoreFileDialogTitle: String,
    val backupRestoreConfirmTitle: String,
    val backupRestoreConfirmMessage: String,
    val backupRestoreConfirmButton: String,
    val backupRestoreSuccessMessage: String,
    val backupFailureMessage: (BackupFailure) -> String,
    val aboutSectionTitle: String,
    val aboutVersionLabel: (version: String) -> String,
    val aboutMadeByLabel: String,
    val aboutPrivacyPolicyLabel: String,
    val aboutRepositoryLink: String,
    val aboutAppLicenseLink: String,
    val aboutLicensesSectionTitle: String,
    val aboutSourceCodeLink: String,
    val aboutViewLicenseLink: String,
    val aboutOpenPdfNotice: String,
)

val settingsStringsEs = SettingsStrings(
    appBarTitle = "Configuración",
    loadingMessage = "Cargando configuración…",
    themeSectionTitle = "Tema",
    themeLight = "Claro",
    themeDark = "Oscuro",
    themeSystem = "Automático",
    languageSectionTitle = "Idioma",
    languageEs = "Español",
    languageEn = "English",
    firstDaySectionTitle = "Primer día de la semana",
    firstDayMonday = dayOfWeekName(DayOfWeek.MONDAY, AppLanguage.ES),
    firstDaySunday = dayOfWeekName(DayOfWeek.SUNDAY, AppLanguage.ES),
    modulesSectionTitle = "Módulos activos",
    moduleCalendar = "Calendario",
    moduleNotes = "Notas",
    moduleBudgets = "Presupuestos",
    moduleExpenses = "Gastos",
    dataFolderSectionTitle = "Carpeta para PDF y copias de seguridad",
    dataFolderDefault = "Predeterminada",
    dataFolderExplanation = "Aquí se guardan los PDF de presupuestos, el logo de empresa y, por defecto, las copias de seguridad. Tus datos y adjuntos se guardan siempre en la carpeta de la app (~/.k34toolbox; en Windows, %APPDATA%\\.k34toolbox).",
    companySectionTitle = "Empresa (para los PDF de presupuestos)",
    companyNamePlaceholder = "Nombre de la empresa",
    companyNifPlaceholder = "NIF/CIF",
    companyAddressPlaceholder = "Dirección",
    companyValidityPlaceholder = "Validez del presupuesto en días (opcional)",
    companySaveButton = "Guardar datos de empresa",
    companyLogoUploadButton = "Subir logo",
    companyLogoChangeButton = "Cambiar logo",
    companyLogoRemoveButton = "Quitar",
    companyLogoFileDialogTitle = "Elegir logo de la empresa",
    companyLogoPreviewContentDescription = "Logo de la empresa",
    attachmentModeSectionTitle = "Adjuntos por defecto",
    attachmentModeCopy = "Copiar archivo",
    attachmentModeLink = "Solo enlazar la ubicación",
    backupSectionTitle = "Copia de seguridad",
    backupLastLabel = { date -> "Última copia: $date" },
    backupNone = "Todavía no se hizo ninguna copia",
    backupCreateButton = "Crear copia de seguridad ahora",
    backupCreateFileDialogTitle = "Guardar copia de seguridad como…",
    backupCreateSuccessMessage = "Copia de seguridad creada correctamente.",
    backupRestoreButton = "Restaurar copia de seguridad",
    backupRestoreFileDialogTitle = "Elegir copia de seguridad (.zip)",
    backupRestoreConfirmTitle = "Restaurar copia de seguridad",
    backupRestoreConfirmMessage = "Esto reemplaza TODOS los datos actuales (calendario, notas, presupuestos, gastos y " +
        "adjuntos) por los de la copia elegida. Antes se guarda una copia .bak de los datos actuales en la carpeta " +
        "de datos. Después de restaurar hay que cerrar y volver a abrir la app para ver los cambios.",
    backupRestoreConfirmButton = "Restaurar",
    backupRestoreSuccessMessage = "Copia restaurada. Cierra y vuelve a abrir la app para ver los cambios.",
    backupFailureMessage = { failure ->
        when (failure) {
            BackupFailure.INVALID_BACKUP -> "El archivo no es una copia de seguridad válida de K34 Toolbox. No se ha cambiado nada."
            BackupFailure.NEWER_SCHEMA -> "Esta copia se hizo con una versión más reciente de K34 Toolbox. Actualiza la app para restaurarla. No se ha cambiado nada."
            BackupFailure.UNSAFE_ENTRY -> "La copia contiene rutas no permitidas y se ha rechazado por seguridad. No se ha cambiado nada."
            BackupFailure.RESTORE_FAILED -> "No se pudo restaurar la copia. Se han recuperado los datos que había antes."
            BackupFailure.CREATE_FAILED -> "No se pudo crear la copia de seguridad en la carpeta elegida."
        }
    },
    aboutSectionTitle = "Acerca de",
    aboutVersionLabel = { version -> "Versión $version" },
    aboutMadeByLabel = "Hecho por K34 Software",
    aboutPrivacyPolicyLabel = "Política de privacidad",
    aboutRepositoryLink = "Código fuente de K34 Toolbox",
    aboutAppLicenseLink = "Licencia (Apache 2.0)",
    aboutLicensesSectionTitle = "Licencias de terceros",
    aboutSourceCodeLink = "Código fuente",
    aboutViewLicenseLink = "Ver licencia",
    aboutOpenPdfNotice = "Usada bajo licencia MPL 2.0 / LGPL 2.1+: requiere aviso de uso y enlace al código fuente.",
)

val settingsStringsEn = SettingsStrings(
    appBarTitle = "Settings",
    loadingMessage = "Loading settings…",
    themeSectionTitle = "Theme",
    themeLight = "Light",
    themeDark = "Dark",
    themeSystem = "Automatic",
    languageSectionTitle = "Language",
    languageEs = "Español",
    languageEn = "English",
    firstDaySectionTitle = "First day of the week",
    firstDayMonday = dayOfWeekName(DayOfWeek.MONDAY, AppLanguage.EN),
    firstDaySunday = dayOfWeekName(DayOfWeek.SUNDAY, AppLanguage.EN),
    modulesSectionTitle = "Active modules",
    moduleCalendar = "Calendar",
    moduleNotes = "Notes",
    moduleBudgets = "Budgets",
    moduleExpenses = "Expenses",
    dataFolderSectionTitle = "Folder for PDFs and backups",
    dataFolderDefault = "Default",
    dataFolderExplanation = "PDF budgets, the company logo and, by default, backups are saved here. Your data and attachments are always kept in the app folder (~/.k34toolbox; on Windows, %APPDATA%\\.k34toolbox).",
    companySectionTitle = "Company (for budget PDFs)",
    companyNamePlaceholder = "Company name",
    companyNifPlaceholder = "Tax ID",
    companyAddressPlaceholder = "Address",
    companyValidityPlaceholder = "Budget validity in days (optional)",
    companySaveButton = "Save company info",
    companyLogoUploadButton = "Upload logo",
    companyLogoChangeButton = "Change logo",
    companyLogoRemoveButton = "Remove",
    companyLogoFileDialogTitle = "Choose company logo",
    companyLogoPreviewContentDescription = "Company logo",
    attachmentModeSectionTitle = "Default attachment mode",
    attachmentModeCopy = "Copy file",
    attachmentModeLink = "Only link the location",
    backupSectionTitle = "Backup",
    backupLastLabel = { date -> "Last backup: $date" },
    backupNone = "No backup has been made yet",
    backupCreateButton = "Create backup now",
    backupCreateFileDialogTitle = "Save backup as…",
    backupCreateSuccessMessage = "Backup created successfully.",
    backupRestoreButton = "Restore backup",
    backupRestoreFileDialogTitle = "Choose backup (.zip)",
    backupRestoreConfirmTitle = "Restore backup",
    backupRestoreConfirmMessage = "This replaces ALL current data (calendar, notes, budgets, expenses and " +
        "attachments) with the data from the chosen backup. A .bak copy of the current data is kept in the data " +
        "folder first. After restoring, you need to close and reopen the app to see the changes.",
    backupRestoreConfirmButton = "Restore",
    backupRestoreSuccessMessage = "Backup restored. Close and reopen the app to see the changes.",
    backupFailureMessage = { failure ->
        when (failure) {
            BackupFailure.INVALID_BACKUP -> "This file is not a valid K34 Toolbox backup. Nothing was changed."
            BackupFailure.NEWER_SCHEMA -> "This backup was made with a newer version of K34 Toolbox. Update the app to restore it. Nothing was changed."
            BackupFailure.UNSAFE_ENTRY -> "The backup contains disallowed paths and was rejected for safety. Nothing was changed."
            BackupFailure.RESTORE_FAILED -> "The backup could not be restored. Your previous data has been put back."
            BackupFailure.CREATE_FAILED -> "The backup could not be created in the chosen folder."
        }
    },
    aboutSectionTitle = "About",
    aboutVersionLabel = { version -> "Version $version" },
    aboutMadeByLabel = "Made by K34 Software",
    aboutPrivacyPolicyLabel = "Privacy policy",
    aboutRepositoryLink = "K34 Toolbox source code",
    aboutAppLicenseLink = "License (Apache 2.0)",
    aboutLicensesSectionTitle = "Third-party licenses",
    aboutSourceCodeLink = "Source code",
    aboutViewLicenseLink = "View license",
    aboutOpenPdfNotice = "Used under the MPL 2.0 / LGPL 2.1+ license: requires notice of use and a link to the source code.",
)

@Composable
fun settingsStrings(): SettingsStrings = when (LocalAppLanguage.current) {
    AppLanguage.ES -> settingsStringsEs
    AppLanguage.EN -> settingsStringsEn
}
