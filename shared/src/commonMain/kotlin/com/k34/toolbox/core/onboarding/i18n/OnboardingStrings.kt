package com.k34.toolbox.core.onboarding.i18n

import androidx.compose.runtime.Composable
import com.k34.toolbox.core.i18n.AppLanguage
import com.k34.toolbox.core.i18n.LocalAppLanguage

data class OnboardingStrings(
    val themeLight: String,
    val themeDark: String,
    val themeSystem: String,
    val moduleCalendar: String,
    val moduleNotes: String,
    val moduleBudgets: String,
    val moduleExpenses: String,
    val folderDefault: String,
    val backButton: String,
    val nextButton: String,
    val finishButton: String,
    val themeStepTitle: String,
    val modulesStepTitle: String,
    val dataFolderStepTitle: String,
    val dataFolderSelectedLabel: (folder: String) -> String,
    val dataFolderDefaultHint: String,
    val dataFolderExplanation: String,
    val useDefaultFolderButton: String,
)

val onboardingStringsEs = OnboardingStrings(
    themeLight = "Claro",
    themeDark = "Oscuro",
    themeSystem = "Automático",
    moduleCalendar = "Calendario",
    moduleNotes = "Notas",
    moduleBudgets = "Presupuestos",
    moduleExpenses = "Gastos",
    folderDefault = "Predeterminada",
    backButton = "Atrás",
    nextButton = "Siguiente",
    finishButton = "Finalizar",
    themeStepTitle = "Elige un tema",
    modulesStepTitle = "Activa los módulos",
    dataFolderStepTitle = "Carpeta para PDF y copias de seguridad",
    dataFolderSelectedLabel = { folder -> "Seleccionada: $folder" },
    dataFolderDefaultHint = "Predeterminada (~/.k34toolbox)",
    dataFolderExplanation = "Aquí se guardan los PDF de presupuestos, el logo de empresa y, por defecto, las copias de seguridad. Tus datos y adjuntos se guardan siempre en la carpeta de la app (~/.k34toolbox; en Windows, %APPDATA%\\.k34toolbox).",
    useDefaultFolderButton = "Usar predeterminada",
)

val onboardingStringsEn = OnboardingStrings(
    themeLight = "Light",
    themeDark = "Dark",
    themeSystem = "Automatic",
    moduleCalendar = "Calendar",
    moduleNotes = "Notes",
    moduleBudgets = "Budgets",
    moduleExpenses = "Expenses",
    folderDefault = "Default",
    backButton = "Back",
    nextButton = "Next",
    finishButton = "Finish",
    themeStepTitle = "Choose a theme",
    modulesStepTitle = "Enable modules",
    dataFolderStepTitle = "Folder for PDFs and backups",
    dataFolderSelectedLabel = { folder -> "Selected: $folder" },
    dataFolderDefaultHint = "Default (~/.k34toolbox)",
    dataFolderExplanation = "PDF budgets, the company logo and, by default, backups are saved here. Your data and attachments are always kept in the app folder (~/.k34toolbox; on Windows, %APPDATA%\\.k34toolbox).",
    useDefaultFolderButton = "Use default",
)

@Composable
fun onboardingStrings(): OnboardingStrings = when (LocalAppLanguage.current) {
    AppLanguage.ES -> onboardingStringsEs
    AppLanguage.EN -> onboardingStringsEn
}
