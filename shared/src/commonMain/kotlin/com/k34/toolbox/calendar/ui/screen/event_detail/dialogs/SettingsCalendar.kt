package com.k34.toolbox.calendar.ui.screen.event_detail.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.k34.toolbox.calendar.domain.usecase.ExportEventsToIcs
import com.k34.toolbox.calendar.ui.viewmodel.CalendarViewModel
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.ColorSwatchRow
import com.k34.toolbox.core.components.CutCornerButton
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.K34_CATEGORY_COLOR_OPTIONS
import com.k34.toolbox.core.components.fromHex
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.designsystem.K34SemanticColors
import com.k34.toolbox.core.settings.AppSettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_arrow_left
import java.awt.FileDialog
import java.io.File
import com.k34.toolbox.calendar.i18n.calendarMainStrings

@Composable
fun SettingsCalendar(
    onBack: () -> Unit = {},
    viewModel: CalendarViewModel = koinInject(),
    settingsRepository: AppSettingsRepository = koinInject(),
    exportEventsToIcs: ExportEventsToIcs = koinInject(),
) {
    val strings = calendarMainStrings()
    val categories = viewModel.categories.collectAsState()
    val settings = remember { settingsRepository.observeSettings() }.collectAsState(initial = null)
    val coroutineScope = rememberCoroutineScope()

    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryColor by remember { mutableStateOf("FF6B6B") }

    var isExporting by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var exportMessageIsError by remember { mutableStateOf(false) }

    // El mensaje de confirmación se limpia solo — no hay Snackbar en el
    // proyecto todavía, este es el primer caso de "aviso breve".
    LaunchedEffect(exportMessage) {
        if (exportMessage != null) {
            delay(4000)
            exportMessage = null
        }
    }

    Column(modifier = Modifier.fillMaxHeight()) {

        Card(
            modifier =
                Modifier.shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    clip = false
                ).height(80.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            elevation = CardDefaults.cardElevation(16.dp),
            border = BorderStroke( 1.dp,MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        ){
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(K34Spacing.md),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = strings.calendarSettingsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = K34Spacing.md),
                    textAlign = TextAlign.Center,
                )

                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_left),
                        contentDescription = strings.backToCalendarDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .width(24.dp)
                            .height(24.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(K34Spacing.md))
        Card(
            modifier = Modifier.padding(horizontal = 16.dp)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(6.dp),
            border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.outline)
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(K34Spacing.md)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = strings.firstDayOfWeekLabel,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(K34Spacing.sm))
                Row(modifier = Modifier.fillMaxWidth()) {
                    val currentFirstDay = settings.value?.firstDayOfWeek ?: "MONDAY"
                    listOf("MONDAY", "SUNDAY").forEach { day ->
                        val isSelected = currentFirstDay == day
                        CutCornerSurface(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = if (day == "MONDAY") K34Spacing.sm else 0.dp),
                            gradientColors = listOf(
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            contentAlignment = Alignment.Center,
                            onClick = {
                                coroutineScope.launch {
                                    settingsRepository.updateFirstDayOfWeek(day)
                                }
                            },
                        ) {
                            Text(
                                strings.weekdayName(day),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                                )
                        }

                    }
                }

                Spacer(modifier = Modifier.height(K34Spacing.lg))
                HorizontalDivider(modifier = Modifier.padding(vertical = K34Spacing.md))
                Spacer(modifier = Modifier.height(K34Spacing.md))

                // Add category section
                Text(strings.addCategoryLabel,     textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,)
                Spacer(modifier = Modifier.height(K34Spacing.sm))

                BorderlessField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = strings.categoryNamePlaceholder,
                    textStyle = MaterialTheme.typography.labelMedium,
                    minLines = 1,
                )
                Spacer(modifier = Modifier.height(K34Spacing.md))

                Text(
                    strings.colorLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                ColorSwatchRow(
                    colorOptions = K34_CATEGORY_COLOR_OPTIONS,
                    selectedColor = newCategoryColor,
                    onColorSelected = { newCategoryColor = it },
                    shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                    showBorder = true,
                    showShadow = true,
                    horizontalSpacing = 0.dp,
                )

                Spacer(modifier = Modifier.height(K34Spacing.md))

                // Create category button
                CutCornerButton(
                    text = strings.createCategoryButton,
                    enabled = newCategoryName.isNotBlank(),
                    onClick = {
                        coroutineScope.launch {
                            viewModel.saveCategory(newCategoryName, newCategoryColor)
                            newCategoryName = ""
                        }
                    },
                )

                Spacer(modifier = Modifier.height(K34Spacing.lg))


                // Categories list
                Text(
                    strings.categoriesLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(K34Spacing.sm))

                categories.value.forEach { category ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = K34Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = Color.fromHex(category.colorHex),
                                    shape = CircleShape,
                                ),
                        )
                        Text(
                            category.name,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = K34Spacing.md),
                        )
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    viewModel.deleteCategory(category.id)
                                }
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(K34Spacing.lg))
                HorizontalDivider(modifier = Modifier.padding(vertical = K34Spacing.md))
                Spacer(modifier = Modifier.height(K34Spacing.md))

                // Exportar calendario
                Text(
                    strings.exportSectionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(K34Spacing.sm))

                CutCornerButton(
                    text = strings.exportIcsButton,
                    enabled = !isExporting,
                    onClick = {
                        isExporting = true
                        coroutineScope.launch {
                            try {
                                val (events, rules) = viewModel.getAllEventsWithRecurrenceRules()
                                val categoriesById = categories.value.associateBy { it.id }
                                val icsContent = exportEventsToIcs(events, rules, categoriesById)

                                val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
                                // FileDialog.isVisible = true bloquea el hilo llamador hasta que el
                                // usuario elige o cancela — es un diálogo AWT modal, así que tiene
                                // que abrirse desde este mismo contexto (el Dispatcher del
                                // coroutineScope de Compose, que corre en el hilo AWT/EDT), nunca
                                // envuelto en withContext(Dispatchers.IO) — eso sí produce el freeze:
                                // AWT no es thread-safe fuera del EDT y mezclar hilos puede colgar la
                                // ventana. AttachmentStorage no tenía este patrón (no abre diálogos),
                                // así que este es el primer caso en el proyecto.
                                val fileDialog = FileDialog(null as java.awt.Frame?, strings.exportDialogTitle, FileDialog.SAVE)
                                fileDialog.file = "calendario-$today.ics"
                                fileDialog.isVisible = true

                                val directory = fileDialog.directory
                                val fileName = fileDialog.file
                                if (directory != null && fileName != null) {
                                    val targetFile = File(directory, fileName)
                                    targetFile.writeText(icsContent)
                                    exportMessageIsError = false
                                    exportMessage = strings.exportSuccessMessage(events.size, targetFile.name)
                                }
                            } catch (e: Exception) {
                                exportMessageIsError = true
                                exportMessage = strings.exportErrorMessage(e.message)
                            } finally {
                                isExporting = false
                            }
                        }
                    },
                )

                exportMessage?.let { message ->
                    Spacer(modifier = Modifier.height(K34Spacing.xs))
                    Text(
                        message,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (exportMessageIsError) MaterialTheme.colorScheme.error else K34SemanticColors.success(),
                    )
                }

                Spacer(modifier = Modifier.height(K34Spacing.md))
            }
        }
    }
}
