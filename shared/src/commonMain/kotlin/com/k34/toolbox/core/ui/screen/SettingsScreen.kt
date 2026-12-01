package com.k34.toolbox.core.ui.screen

import com.k34.toolbox.core.util.AppLinks
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.ConfirmDialog
import com.k34.toolbox.core.components.CutCornerButton
import com.k34.toolbox.core.components.EmptyState
import com.k34.toolbox.core.components.SavingIndicator
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.designsystem.K34SemanticColors
import com.k34.toolbox.core.designsystem.K34ThemeMode
import com.k34.toolbox.core.settings.AppSettings
import com.k34.toolbox.core.ui.i18n.SettingsStrings
import com.k34.toolbox.core.ui.i18n.settingsStrings
import com.k34.toolbox.core.ui.viewmodel.SettingsCoreViewModel
import com.k34.toolbox.core.util.appVersion
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_budgets
import toolbox.shared.generated.resources.ic_calendar
import toolbox.shared.generated.resources.ic_expenses
import toolbox.shared.generated.resources.ic_folder
import toolbox.shared.generated.resources.ic_notes
import toolbox.shared.generated.resources.ic_settings
import java.awt.Desktop
import java.awt.FileDialog
import java.io.File
import java.net.URI

/// Pantalla de Configuración global de la app (AppSettings): tema, idioma, primer
/// día de la semana, módulos activos, carpeta de datos y copia de seguridad.
/// Siempre disponible como pestaña propia (ModuleRegistry la agrega sin condición).
/// Distinta de SettingsCalendar.kt (ajustes de solo Calendario, inyecta el
/// repositorio directo); esta pantalla es de nivel app, con su propio ViewModel
/// como el resto de módulos.
@Preview
@Composable
fun SettingsCoreScreen(
    viewModel: SettingsCoreViewModel = koinInject(),
) {
    val settings by viewModel.settings.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val strings = settingsStrings()
    val scope = rememberCoroutineScope()
    var restoreMessage by remember { mutableStateOf<String?>(null) }
    var backupCreateMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(K34Spacing.md)) {
            Card(
                modifier = Modifier.fillMaxWidth().height(80.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = K34Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_settings),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(24.dp).height(24.dp),
                    )
                    Spacer(modifier = Modifier.width(K34Spacing.sm))
                    Text(
                        text = strings.appBarTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(K34Spacing.md))

            val currentSettings = settings
            if (currentSettings == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(icon = Res.drawable.ic_settings, message = strings.loadingMessage)
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(6.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(K34Spacing.lg)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(K34Spacing.lg),
                    ) {
                        ThemeSection(
                            strings,
                            currentSettings.theme,
                            onThemeSelected = viewModel::updateTheme
                        )

                        HorizontalDivider()

                        LanguageSection(
                            strings,
                            currentSettings.language,
                            onLanguageSelected = viewModel::updateLanguage
                        )

                        HorizontalDivider()

                        FirstDayOfWeekSection(
                            strings,
                            currentSettings.firstDayOfWeek,
                            onDaySelected = viewModel::updateFirstDayOfWeek
                        )

                        HorizontalDivider()

                        ModulesSection(
                            strings = strings,
                            settings = currentSettings,
                            onModulesChanged = viewModel::updateModulesEnabled,
                        )

                        HorizontalDivider()

                        DataFolderSection(strings, currentSettings.dataFolderPath)

                        HorizontalDivider()

                        CompanySection(
                            strings = strings,
                            companyName = currentSettings.companyName,
                            companyNif = currentSettings.companyNif,
                            companyAddress = currentSettings.companyAddress,
                            budgetValidityDays = currentSettings.budgetValidityDays,
                            companyLogoPath = currentSettings.companyLogoPath,
                            onSave = { name, nif, address, days ->
                                viewModel.updateCompanyInfo(name, nif, address)
                                viewModel.updateBudgetValidityDays(days)
                            },
                            onLogoSelected = viewModel::uploadCompanyLogo,
                            onLogoRemoved = viewModel::removeCompanyLogo,
                        )

                        HorizontalDivider()

                        AttachmentModeSection(
                            strings = strings,
                            selectedMode = currentSettings.defaultAttachmentMode,
                            onModeSelected = viewModel::updateDefaultAttachmentMode,
                        )

                        HorizontalDivider()

                        BackupSection(
                            strings = strings,
                            lastBackupAt = currentSettings.lastBackupAt,
                            defaultDirectory = currentSettings.dataFolderPath,
                            backupCreateMessage = backupCreateMessage,
                            onBackupDestinationSelected = { path ->
                                backupCreateMessage = null
                                scope.launch {
                                    val failure = viewModel.createBackupNow(path)
                                    backupCreateMessage = failure?.let { strings.backupFailureMessage(it) }
                                        ?: strings.backupCreateSuccessMessage
                                }
                            },
                            restoreMessage = restoreMessage,
                            onRestoreSelected = { path ->
                                restoreMessage = null
                                scope.launch {
                                    val failure = viewModel.restoreBackup(path)
                                    restoreMessage = failure?.let { strings.backupFailureMessage(it) }
                                        ?: strings.backupRestoreSuccessMessage
                                }
                            },
                        )

                        HorizontalDivider()

                        AboutSection(strings)
                    }
                }
            }
        }

        SavingIndicator(
            isSaving = isSaving,
            modifier = Modifier
                .padding(K34Spacing.md),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ThemeSection(
    strings: SettingsStrings,
    selectedTheme: K34ThemeMode,
    onThemeSelected: (K34ThemeMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.themeSectionTitle)
        K34ThemeMode.entries.forEach { theme ->
            val isSelected = selectedTheme == theme
            SelectableOptionRow(isSelected = isSelected, onClick = { onThemeSelected(theme) }) {
                Text(
                    when (theme) {
                        K34ThemeMode.LIGHT -> strings.themeLight
                        K34ThemeMode.DARK -> strings.themeDark
                        K34ThemeMode.SYSTEM -> strings.themeSystem
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LanguageSection(
    strings: SettingsStrings,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.languageSectionTitle)
        listOf("es" to strings.languageEs, "en" to strings.languageEn).forEach { (code, label) ->
            val isSelected = selectedLanguage == code
            SelectableOptionRow(isSelected = isSelected, onClick = { onLanguageSelected(code) }) {
                Text(label, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FirstDayOfWeekSection(
    strings: SettingsStrings,
    selectedDay: String,
    onDaySelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.firstDaySectionTitle)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            listOf(
                "MONDAY" to strings.firstDayMonday,
                "SUNDAY" to strings.firstDaySunday
            ).forEach { (value, label) ->
                val isSelected = selectedDay == value
                SelectableOptionRow(
                    isSelected = isSelected,
                    onClick = { onDaySelected(value) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(label, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ModulesSection(
    strings: SettingsStrings,
    settings: AppSettings,
    onModulesChanged: (calendar: Boolean, notes: Boolean, budgets: Boolean, expenses: Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.modulesSectionTitle)
        ModuleToggleRow(
            Res.drawable.ic_calendar,
            strings.moduleCalendar,
            settings.calendarEnabled
        ) { enabled ->
            onModulesChanged(
                enabled,
                settings.notesEnabled,
                settings.budgetsEnabled,
                settings.expensesEnabled
            )
        }
        ModuleToggleRow(
            Res.drawable.ic_notes,
            strings.moduleNotes,
            settings.notesEnabled
        ) { enabled ->
            onModulesChanged(
                settings.calendarEnabled,
                enabled,
                settings.budgetsEnabled,
                settings.expensesEnabled
            )
        }
        ModuleToggleRow(
            Res.drawable.ic_budgets,
            strings.moduleBudgets,
            settings.budgetsEnabled
        ) { enabled ->
            onModulesChanged(
                settings.calendarEnabled,
                settings.notesEnabled,
                enabled,
                settings.expensesEnabled
            )
        }
        ModuleToggleRow(
            Res.drawable.ic_expenses,
            strings.moduleExpenses,
            settings.expensesEnabled
        ) { enabled ->
            onModulesChanged(
                settings.calendarEnabled,
                settings.notesEnabled,
                settings.budgetsEnabled,
                enabled
            )
        }
    }
}

@Composable
private fun ModuleToggleRow(
    icon: DrawableResource,
    label: String,
    enabled: Boolean,
    onChanged: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(10.dp))
            .padding(horizontal = K34Spacing.md, vertical = K34Spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(20.dp).height(20.dp),
            )
            Text(label)
        }
        Switch(checked = enabled, onCheckedChange = onChanged)
    }
}

@Composable
private fun DataFolderSection(strings: SettingsStrings, dataFolderPath: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.dataFolderSectionTitle)
        Text(
            strings.dataFolderExplanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_folder),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(18.dp).height(18.dp),
            )
            Text(
                dataFolderPath ?: strings.dataFolderDefault,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/// Datos de la empresa que emite los presupuestos (nombre/NIF/dirección) y
/// duración de validez en días (puede quedar sin definir: null = sin vencimiento
/// en el PDF). Se usa tanto aquí como en el diálogo rápido que aparece la primera
/// vez que se imprime/envía un presupuesto sin estos datos configurados —
/// ambos escriben a los mismos campos de AppSettings.
@Composable
private fun CompanySection(
    strings: SettingsStrings,
    companyName: String,
    companyNif: String,
    companyAddress: String,
    budgetValidityDays: Int?,
    companyLogoPath: String?,
    onSave: (name: String, nif: String, address: String, validityDays: Int?) -> Unit,
    onLogoSelected: (path: String) -> Unit,
    onLogoRemoved: () -> Unit,
) {
    var name by remember { mutableStateOf(companyName) }
    var nif by remember { mutableStateOf(companyNif) }
    var address by remember { mutableStateOf(companyAddress) }
    var validityDaysText by remember { mutableStateOf(budgetValidityDays?.toString() ?: "") }

    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.companySectionTitle)

        CompanyLogoPicker(
            strings = strings,
            logoPath = companyLogoPath,
            onLogoSelected = onLogoSelected,
            onLogoRemoved = onLogoRemoved,
        )
        Spacer(modifier = Modifier.height(K34Spacing.xs))

        BorderlessField(
            value = name,
            onValueChange = { name = it },
            placeholder = strings.companyNamePlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = nif,
            onValueChange = { nif = it },
            placeholder = strings.companyNifPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = address,
            onValueChange = { address = it },
            placeholder = strings.companyAddressPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = validityDaysText,
            onValueChange = { validityDaysText = it },
            placeholder = strings.companyValidityPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(K34Spacing.xs))
        CutCornerButton(
            text = strings.companySaveButton,
            enabled = name.isNotBlank(),
            onClick = { onSave(name, nif, address, validityDaysText.toIntOrNull()) },
        )
    }
}

/// Logo de la empresa (opcional) que se incluye en la cabecera del PDF de
/// presupuestos (ver BudgetPdfGenerator). Al elegir un archivo se copia a una
/// ruta fija dentro de la carpeta de datos (ver
/// SettingsCoreViewModel.uploadCompanyLogo) para no depender de que el archivo
/// original elegido siga existiendo en su ubicación de origen.
@Composable
private fun CompanyLogoPicker(
    strings: SettingsStrings,
    logoPath: String?,
    onLogoSelected: (path: String) -> Unit,
    onLogoRemoved: () -> Unit,
) {
    val logoBitmap = remember(logoPath) {
        logoPath?.let { path ->
            runCatching {
                org.jetbrains.skia.Image.makeFromEncoded(File(path).readBytes())
                    .toComposeImageBitmap()
            }.getOrNull()
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(56.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceContainerLow,
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (logoBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = logoBitmap,
                    contentDescription = strings.companyLogoPreviewContentDescription,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_folder),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(20.dp).height(20.dp),
                )
            }
        }

        OutlinedButton(
            onClick = {
                // Mismo patrón que el resto de FileDialog en esta pantalla:
                // invocado directo en el hilo del click, nunca envuelto en
                // withContext(Dispatchers.IO).
                val fileDialog = FileDialog(
                    null as java.awt.Frame?,
                    strings.companyLogoFileDialogTitle,
                    FileDialog.LOAD
                )
                fileDialog.isVisible = true

                val directory = fileDialog.directory
                val fileName = fileDialog.file
                if (directory != null && fileName != null) {
                    onLogoSelected(File(directory, fileName).absolutePath)
                }
            },
        ) {
            Text(if (logoPath != null) strings.companyLogoChangeButton else strings.companyLogoUploadButton)
        }

        if (logoPath != null) {
            OutlinedButton(onClick = onLogoRemoved) {
                Text(strings.companyLogoRemoveButton)
            }
        }
    }
}

/// Modo por defecto al adjuntar un archivo (a una nota, a un presupuesto, etc.):
/// "copy" copia el archivo dentro de la carpeta de datos de la app (sobrevive si
/// se borra/mueve el original); "link" solo guarda la ruta (más liviano, pero se
/// rompe si el archivo original desaparece). El selector al vuelo al adjuntar
/// parte preseleccionado con este valor, pero se puede cambiar puntualmente.
@Composable
private fun AttachmentModeSection(
    strings: SettingsStrings,
    selectedMode: String,
    onModeSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.attachmentModeSectionTitle)
        listOf(
            "copy" to strings.attachmentModeCopy,
            "link" to strings.attachmentModeLink
        ).forEach { (mode, label) ->
            val isSelected = selectedMode == mode
            SelectableOptionRow(isSelected = isSelected, onClick = { onModeSelected(mode) }) {
                Text(label, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BackupSection(
    strings: SettingsStrings,
    lastBackupAt: kotlin.time.Instant?,
    defaultDirectory: String?,
    backupCreateMessage: String?,
    onBackupDestinationSelected: (path: String) -> Unit,
    restoreMessage: String?,
    onRestoreSelected: (path: String) -> Unit,
) {
    // pendingRestorePath != null mientras se espera confirmación del usuario tras
    // elegir el .zip; se limpia al confirmar (dispara onRestoreSelected) o cancelar.
    var pendingRestorePath by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.backupSectionTitle)
        Text(
            text = lastBackupAt?.let { instant ->
                strings.backupLastLabel(instant.toLocalDateTime(TimeZone.UTC).date.toString())
            } ?: strings.backupNone,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(K34Spacing.xs))
        CutCornerButton(
            text = strings.backupCreateButton,
            onClick = {
                // Mismo patrón que el FileDialog.LOAD de restaurar más abajo: se
                // invoca directo en este hilo del click, nunca envuelto en
                // withContext(Dispatchers.IO), o se cuelga la ventana.
                val today = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.UTC).date
                val fileDialog = FileDialog(
                    null as java.awt.Frame?,
                    strings.backupCreateFileDialogTitle,
                    FileDialog.SAVE
                )
                fileDialog.file = "backup-$today.zip"
                defaultDirectory?.let { fileDialog.directory = it }
                fileDialog.isVisible = true

                val directory = fileDialog.directory
                val fileName = fileDialog.file
                if (directory != null && fileName != null) {
                    val path = if (fileName.endsWith(".zip")) fileName else "$fileName.zip"
                    onBackupDestinationSelected(File(directory, path).absolutePath)
                }
            },
        )
        backupCreateMessage?.let { message ->
            Spacer(modifier = Modifier.height(K34Spacing.xs))
            Text(
                message,
                style = MaterialTheme.typography.labelSmall,
                color = K34SemanticColors.success(),
            )
        }
        Spacer(modifier = Modifier.height(K34Spacing.xs))
        OutlinedButton(
            onClick = {
                // Mismo patrón que en SettingsCalendar.kt: FileDialog.isVisible = true
                // es un diálogo AWT modal que bloquea el hilo llamador — se invoca
                // directo en este mismo contexto (hilo AWT/EDT del click de Compose),
                // nunca envuelto en withContext(Dispatchers.IO), o se cuelga la ventana.
                val fileDialog = FileDialog(
                    null as java.awt.Frame?,
                    strings.backupRestoreFileDialogTitle,
                    FileDialog.LOAD
                )
                fileDialog.file = "*.zip"
                defaultDirectory?.let { fileDialog.directory = it }
                fileDialog.isVisible = true

                val directory = fileDialog.directory
                val fileName = fileDialog.file
                if (directory != null && fileName != null) {
                    pendingRestorePath = File(directory, fileName).absolutePath
                }
            },
        ) {
            Text(strings.backupRestoreButton)
        }

        restoreMessage?.let { message ->
            Spacer(modifier = Modifier.height(K34Spacing.xs))
            Text(
                message,
                style = MaterialTheme.typography.labelSmall,
                color = K34SemanticColors.success(),
            )
        }
    }

    val restorePath = pendingRestorePath
    if (restorePath != null) {
        ConfirmDialog(
            title = strings.backupRestoreConfirmTitle,
            message = strings.backupRestoreConfirmMessage,
            onConfirm = {
                onRestoreSelected(restorePath)
                pendingRestorePath = null
            },
            onCancel = { pendingRestorePath = null },
            confirmText = strings.backupRestoreConfirmButton,
            isDestructive = true,
        )
    }
}

private fun openUrl(url: String) {
    // Mismo patrón defensivo que los Desktop.getDesktop().open(File) de
    // NotesScreen/BudgetsScreen: nunca debe tirar la app abajo si el navegador
    // por defecto no está configurado o el entorno no soporta Desktop.browse.
    runCatching { Desktop.getDesktop().browse(URI(url)) }
}

/// Librería de terceros para la lista de licencias de "Acerca de". Las que
/// exigen atribución explícita con enlace a fuente (dual/copyleft: MPL, LGPL,
/// GPL) marcan requiresAttribution=true para resaltarse visualmente distintas
/// del resto (Apache 2.0 / MIT, que solo piden nombre+licencia).
private data class ThirdPartyLibrary(
    val name: String,
    val license: String,
    val sourceUrl: String,
    val requiresAttribution: Boolean = false,
    val licenseUrl: String? = null,
)

// Lo principal de lo que se distribuye dentro de la app. La lista completa,
// generada desde las dependencias reales, está en THIRD_PARTY_LICENSES.md
// (`./gradlew :desktopApp:updateThirdPartyLicenses`); si se añade o quita una
// dependencia importante, actualiza también esta lista.
private val THIRD_PARTY_LIBRARIES = listOf(
    ThirdPartyLibrary(
        name = "Kotlin stdlib / kotlinx-coroutines",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/JetBrains/kotlin",
    ),
    ThirdPartyLibrary(
        name = "Compose Multiplatform (incl. Material3, Skiko)",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/JetBrains/compose-multiplatform",
    ),
    ThirdPartyLibrary(
        name = "AndroidX Lifecycle (Kotlin Multiplatform)",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/JetBrains/androidx",
    ),
    ThirdPartyLibrary(
        name = "kotlinx-datetime",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/Kotlin/kotlinx-datetime",
    ),
    ThirdPartyLibrary(
        name = "kotlinx-serialization",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/Kotlin/kotlinx.serialization",
    ),
    ThirdPartyLibrary(
        name = "SQLDelight",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/cashapp/sqldelight",
    ),
    ThirdPartyLibrary(
        name = "sqlite-jdbc",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/xerial/sqlite-jdbc",
    ),
    ThirdPartyLibrary(
        name = "SQLite",
        license = "Public domain",
        sourceUrl = "https://sqlite.org/copyright.html",
    ),
    ThirdPartyLibrary(
        name = "Koin",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/InsertKoinIO/koin",
    ),
    ThirdPartyLibrary(
        name = "Multiplatform Markdown Renderer",
        license = "Apache 2.0",
        sourceUrl = "https://github.com/mikepenz/multiplatform-markdown-renderer",
    ),
    ThirdPartyLibrary(
        name = "OpenPDF",
        license = "MPL 2.0 / LGPL 2.1+",
        sourceUrl = "https://github.com/LibrePDF/OpenPDF",
        requiresAttribution = true,
        licenseUrl = "https://www.mozilla.org/en-US/MPL/2.0/",
    ),
    ThirdPartyLibrary(
        name = "Feather Icons",
        license = "MIT",
        sourceUrl = "https://github.com/feathericons/feather",
    ),
    ThirdPartyLibrary(
        name = "OpenJDK runtime",
        license = "GPLv2 + Classpath Exception",
        sourceUrl = "https://openjdk.org",
        requiresAttribution = true,
        licenseUrl = "https://openjdk.org/legal/gplv2+ce.html",
    ),
)

@Composable
private fun AboutSection(strings: SettingsStrings) {
    Column(modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
        ,verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionTitle(strings.aboutSectionTitle)

        Text("K34 Toolbox", style = MaterialTheme.typography.titleMedium)
        Text(
            strings.aboutVersionLabel(appVersion),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(K34Spacing.xs))

        Text(strings.aboutMadeByLabel, style = MaterialTheme.typography.bodyMedium)
        Text(
            AppLinks.WEBSITE.removePrefix("https://"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { openUrl(AppLinks.WEBSITE) },
        )

        Spacer(modifier = Modifier.height(K34Spacing.xs))

        Text(
            strings.aboutPrivacyPolicyLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { openUrl(AppLinks.PRIVACY) },
        )
        Text(
            strings.aboutRepositoryLink,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { openUrl(AppLinks.REPOSITORY) },
        )
        Text(
            strings.aboutAppLicenseLink,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { openUrl(AppLinks.LICENSE) },
        )

        Spacer(modifier = Modifier.height(K34Spacing.xs))

        var listLicencias by remember { mutableStateOf(false) }
        Text(
            strings.aboutLicensesSectionTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable(true, onClick = {
                listLicencias = !listLicencias
            })
        )

        if (listLicencias){
        Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
            THIRD_PARTY_LIBRARIES.forEach { library ->
                ThirdPartyLicenseRow(strings, library)
            }
        }
        }
    }
}

@Composable
private fun ThirdPartyLicenseRow(strings: SettingsStrings, library: ThirdPartyLibrary) {
    val licenseColor = if (library.requiresAttribution) {
        K34SemanticColors.warning()
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
            Text(
                library.name,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(library.license, style = MaterialTheme.typography.labelSmall, color = licenseColor)
        }

        if (library.requiresAttribution) {
            Text(
                strings.aboutOpenPdfNotice,
                style = MaterialTheme.typography.labelSmall,
                color = K34SemanticColors.warning(),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(K34Spacing.md)) {
            Text(
                strings.aboutSourceCodeLink,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { openUrl(library.sourceUrl) },
            )
            library.licenseUrl?.let { licenseUrl ->
                Text(
                    strings.aboutViewLicenseLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { openUrl(licenseUrl) },
                )
            }
        }
    }
}
