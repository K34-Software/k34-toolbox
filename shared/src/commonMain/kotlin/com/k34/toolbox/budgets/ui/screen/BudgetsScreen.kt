package com.k34.toolbox.budgets.ui.screen

import com.k34.toolbox.budgets.domain.usecase.BudgetMath
import com.k34.toolbox.budgets.domain.usecase.BudgetTotals
import com.k34.toolbox.core.i18n.LocalAppLanguage
import com.k34.toolbox.budgets.pdf.budgetPdfStrings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.k34.toolbox.core.designsystem.K34SemanticColors
import androidx.compose.ui.unit.dp
import com.k34.toolbox.budgets.domain.model.Article
import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.model.Client
import com.k34.toolbox.budgets.pdf.BudgetPdfData
import com.k34.toolbox.budgets.pdf.BudgetPdfGenerator
import com.k34.toolbox.budgets.i18n.BudgetsStrings
import com.k34.toolbox.budgets.i18n.budgetsStrings
import com.k34.toolbox.budgets.ui.viewmodel.BudgetsViewModel
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.ConfirmDialog
import com.k34.toolbox.core.components.CutCornerButton
import com.k34.toolbox.core.components.CutCornerDialog
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.EmptyState
import com.k34.toolbox.core.components.SavingIndicator
import com.k34.toolbox.core.components.SearchableSelectionDialog
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.designsystem.readableOn
import com.k34.toolbox.core.ui.viewmodel.SettingsCoreViewModel
import com.k34.toolbox.core.util.formatAsCurrency
import com.k34.toolbox.core.util.parseAmountToCents
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_budgets
import toolbox.shared.generated.resources.ic_check
import toolbox.shared.generated.resources.ic_clipboard
import toolbox.shared.generated.resources.ic_close
import toolbox.shared.generated.resources.ic_delete
import toolbox.shared.generated.resources.ic_edit
import toolbox.shared.generated.resources.ic_mail
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_people
import toolbox.shared.generated.resources.ic_person
import toolbox.shared.generated.resources.ic_plus
import toolbox.shared.generated.resources.ic_print
import toolbox.shared.generated.resources.ic_search
import toolbox.shared.generated.resources.ic_send
import toolbox.shared.generated.resources.ic_tag
import java.awt.Desktop
import java.io.File
import kotlin.collections.set
import kotlin.time.Duration.Companion.days

/// Pantalla del módulo Presupuestos: lista a la izquierda, detalle/creación a la
/// derecha — mismo layout de dos columnas que Calendario y Notas, mismos
/// componentes compartidos (EmptyState, CutCornerButton, SavingIndicator,
/// SelectableOptionRow) y mismas transiciones (AnimatedContent con crossfade).
@Composable
fun BudgetsScreen(
    viewModel: BudgetsViewModel = koinInject(),
    settingsViewModel: SettingsCoreViewModel = koinInject(),
) {
    val strings = budgetsStrings()
    val pdfStrings = budgetPdfStrings(LocalAppLanguage.current)
    val budgets by viewModel.budgets.collectAsState()
    val clients by viewModel.clients.collectAsState()
    val articles by viewModel.articles.collectAsState()
    val selectedBudgetId by viewModel.selectedBudgetId.collectAsState()
    val lines by viewModel.lines.collectAsState()
    val totals by viewModel.totals.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val appSettings by settingsViewModel.settings.collectAsState()
    val pdfGenerator = remember { BudgetPdfGenerator() }
    val scope = rememberCoroutineScope()

    var showHeaderMenu by remember { mutableStateOf(false) }

    var showNewPresupuesto by remember { mutableStateOf(false) }
    var isEditingSelected by remember { mutableStateOf(false) }
    var showEditorMenu by remember { mutableStateOf(false) }
    var confirmDeleteBudgetId by remember { mutableStateOf<Long?>(null) }

    // "Imprimir"/"Enviar" piden datos de empresa antes de generar el PDF si
    // todavía no están configurados (CutCornerDialog de configuración rápida).
    // pendingPrintAction recibe los datos recién confirmados en el diálogo
    // directamente como parámetros — así el PDF usa siempre los valores que el
    // usuario acaba de escribir, sin depender del timing async de settings.
    var showCompanyInfoDialog by remember { mutableStateOf(false) }
    var pendingPrintAction by remember {
        mutableStateOf<((companyName: String, companyNif: String, companyAddress: String, validityDays: Int?) -> Unit)?>(
            null
        )
    }

    fun generateBudgetPdf(
        budget: Budget,
        client: Client,
        openFolderInsteadOfFile: Boolean,
        companyName: String,
        companyNif: String,
        companyAddress: String,
        validityDays: Int?,
    ) {
        val dataFolder = appSettings?.dataFolderPath ?: return
        scope.launch {
            val validUntil = validityDays?.let { days ->
                (budget.createdAt + days.days).toLocalDateTime(TimeZone.currentSystemDefault()).date
            }
            val destinationPath = "$dataFolder/presupuestos/presupuesto-${budget.id}.pdf"
            pdfGenerator.generate(
                destinationPath,
                BudgetPdfData(
                    budget = budget,
                    lines = lines,
                    client = client,
                    companyName = companyName,
                    companyNif = companyNif,
                    companyAddress = companyAddress,
                    companyLogoPath = appSettings?.companyLogoPath,
                    validUntil = validUntil,
                    strings = pdfStrings,
                ),
            )
            runCatching {
                if (Desktop.isDesktopSupported()) {
                    val target = File(destinationPath)
                    if (openFolderInsteadOfFile) {
                        Desktop.getDesktop().open(target.parentFile)
                    } else {
                        Desktop.getDesktop().open(target)
                    }
                }
            }
        }
    }

    fun requireCompanyInfoThenGeneratePdf(
        budget: Budget, client: Client, openFolderInsteadOfFile: Boolean
    ) {
        val settings = appSettings
        if (settings == null || settings.companyName.isBlank()) {
            pendingPrintAction = { companyName, companyNif, companyAddress, validityDays ->
                generateBudgetPdf(
                    budget,
                    client,
                    openFolderInsteadOfFile,
                    companyName,
                    companyNif,
                    companyAddress,
                    validityDays
                )
            }
            showCompanyInfoDialog = true
        } else {
            generateBudgetPdf(
                budget,
                client,
                openFolderInsteadOfFile,
                settings.companyName,
                settings.companyNif,
                settings.companyAddress,
                settings.budgetValidityDays,
            )
        }
    }

    // Formulario de cliente + línea nueva (para "Nuevo presupuesto" y para agregar
    // líneas mientras se edita uno existente)
    var clientName by remember { mutableStateOf("") }
    var clientNif by remember { mutableStateOf("") }
    var clientAddress by remember { mutableStateOf("") }
    var newLineFields by remember { mutableStateOf(LineFormFields()) }
    var editingLine by remember { mutableStateOf<BudgetLine?>(null) }
    var newBudgetNote by remember { mutableStateOf("") }
    var showSelecClientDialog by remember { mutableStateOf(false) }
    var showEditClientDialog by remember { mutableStateOf(false) }
    var showNewClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<Client?>(null) }
    var clientPendingDeletion by remember { mutableStateOf<Client?>(null) }

    var showEditArticlesDialog by remember { mutableStateOf(false) }
    var showNewArticleDialog by remember { mutableStateOf(false) }
    var editingArticle by remember { mutableStateOf<Article?>(null) }
    var articlePendingDeletion by remember { mutableStateOf<Article?>(null) }

    var filterAceptado by remember { mutableStateOf(true) }
    var filterRechazado by remember { mutableStateOf(true) }
    var filterBorrador by remember { mutableStateOf(true) }
    var filterEnviado by remember { mutableStateOf(true) }


    fun resetNewBudgetFields() {
        clientName = ""
        clientNif = ""
        clientAddress = ""
        newLineFields = LineFormFields()
        editingLine = null
        newBudgetNote = ""
    }

    // Precarga el formulario de línea con los datos de una línea existente y
    // cambia AddLineForm a modo "actualizar" (ver editingLine más abajo).
    fun startEditingLine(line: BudgetLine) {
        editingLine = line
        newLineFields = LineFormFields(
            concept = line.concept,
            description = line.description,
            quantity = line.quantity.toString(),
            unitPrice = line.unitPriceCents.formatAsCurrency(),
            vat = line.vatPercentage.toString(),
            withholding = line.witholdingPercentage.toString(),
        )
    }

    fun cancelEditingLine() {
        editingLine = null
        newLineFields = LineFormFields()
    }

    val selectedBudget = budgets.find { it.id == selectedBudgetId }
    val selectedClient = selectedBudget?.let { budget -> clients.find { it.id == budget.clientId } }

    val panelKey = when {
        showNewPresupuesto -> "new"
        selectedBudget != null -> "view-${selectedBudget.id}-$isEditingSelected"
        else -> "empty"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxSize().padding(K34Spacing.md)
        ) {
            // ========================================
            // Bloque 1: Lista de presupuestos
            // ========================================
            Column(modifier = Modifier.fillMaxHeight().weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                        .padding(horizontal = K34Spacing.md).shadow(
                            elevation = 16.dp, shape = RoundedCornerShape(28.dp), clip = false
                        ).clip(shape = RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh).border(
                            (1.dp),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(28.dp)
                        ).padding(horizontal = K34Spacing.md),
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    Text(
                        text = strings.screenTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false
                    )

                    Box {
                        IconButton(
                            onClick = { showHeaderMenu = true }, modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_plus),
                                contentDescription = strings.newButtonContentDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showHeaderMenu,
                            onDismissRequest = { showHeaderMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.newBudgetLabel) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_plus),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    viewModel.startNewBudget()
                                    resetNewBudgetFields()
                                    isEditingSelected = false
                                    showNewPresupuesto = true
                                    showHeaderMenu = false
                                }, contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ), modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.newClientTitle) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_person),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showNewClientDialog = true
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ),
                                modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.clientsListMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_people),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showEditClientDialog = true
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ),
                                modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.newArticleMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_tag),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showNewArticleDialog = true
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ),
                                modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.articlesListMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_clipboard),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showEditArticlesDialog = true
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ),
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    }
                }


                Spacer(modifier = Modifier.height(K34Spacing.md))
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxHeight(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(6.dp),
                    border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(K34Spacing.md)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                    ) {
                        var query by remember { mutableStateOf("") }
                        val isSearching = query.isNotBlank()

                        val matchingBudgets = budgets.filter { budget ->
                            val statusMatches = when (budget.status) {
                                "accepted" -> filterAceptado
                                "draft" -> filterBorrador
                                "sent" -> filterEnviado
                                "rejected" -> filterRechazado
                                else -> true
                            }
                            if (!statusMatches) return@filter false
                            if (!isSearching) return@filter true

                            val client = clients.find { it.id == budget.clientId }
                            client?.name?.contains(
                                query, ignoreCase = true
                            ) == true || client?.nif?.contains(query, ignoreCase = true) == true
                        }

                        BorderlessField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = strings.searchByNameOrNifPlaceholder,
                            textStyle = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                        ) {
                            StatusFilterChip(
                                label = "Borrador",
                                status = "draft",
                                checked = filterBorrador,
                                onToggle = { filterBorrador = !filterBorrador },
                                modifier = Modifier.weight(1f),
                            )
                            StatusFilterChip(
                                label = "Enviado",
                                status = "sent",
                                checked = filterEnviado,
                                onToggle = { filterEnviado = !filterEnviado },
                                modifier = Modifier.weight(1f),
                            )
                            StatusFilterChip(
                                label = "Aceptados",
                                status = "accepted",
                                checked = filterAceptado,
                                onToggle = { filterAceptado = !filterAceptado },
                                modifier = Modifier.weight(1f),
                            )
                            StatusFilterChip(
                                label = "Rechazado",
                                status = "rejected",
                                checked = filterRechazado,
                                onToggle = { filterRechazado = !filterRechazado },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        if (matchingBudgets.isEmpty()) {
                            EmptyState(
                                icon = Res.drawable.ic_budgets,
                                message = if (isSearching) strings.noResultsFor(query) else strings.noBudgetsYet,
                            )
                        }

                        matchingBudgets.forEach { budget ->
                            val client = clients.find { it.id == budget.clientId }
                            val budgetStatusColor = statusColor(budget.status)
                            val isSelected = selectedBudgetId == budget.id && !showNewPresupuesto
                            CutCornerSurface(
                                modifier = Modifier.fillMaxWidth(),
                                gradientColors = if (isSelected) {
                                    listOf(budgetStatusColor.copy(alpha = 0.15f))
                                } else {
                                    listOf(budgetStatusColor.copy(alpha = 0.05f))
                                },
                                borderColor = budgetStatusColor,
                                borderWidth = if (isSelected) 4.dp else 2.dp,
                                contentPadding = K34Spacing.md,
                                onClick = {
                                    showNewPresupuesto = false
                                    isEditingSelected = false
                                    viewModel.selectBudget(budget.id)
                                }) {
                                Column(modifier = Modifier.fillMaxWidth()) {

                                    Text(
                                        client?.name ?: strings.noClient,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        softWrap = false,
                                    )

                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            statusLabel(budget.status, strings),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor(budget.status),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                        Text(
                                            " · ${budget.totalAmountCents.formatAsCurrency()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(K34Spacing.md))

            // ========================================
            // Bloque 2: crear / ver / editar
            // ========================================
            Column(modifier = Modifier.fillMaxHeight().weight(3f)) {
                CutCornerSurface(
                    modifier = Modifier.fillMaxWidth().weight(3f),
                    gradientColors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    contentPadding = K34Spacing.lg,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (selectedBudget != null && !showNewPresupuesto) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {

                                val budgetStatusColor = statusColor(selectedBudget.status)
                                CutCornerSurface(
                                    modifier = Modifier,
                                    gradientColors = listOf(budgetStatusColor.copy(alpha = 0.15f)),
                                    borderColor = budgetStatusColor,
                                    contentPadding = K34Spacing.sm,
                                ) {
                                    Text(
                                        statusLabel(selectedBudget.status, strings),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = budgetStatusColor,
                                    )
                                }


                                Box {
                                    IconButton(
                                        onClick = { showEditorMenu = true },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_menu_dots),
                                            contentDescription = strings.budgetMenuContentDescription,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showEditorMenu,
                                        onDismissRequest = { showEditorMenu = false },
                                    ) {
                                        if (!isEditingSelected) {
                                            DropdownMenuItem(
                                                text = { Text(strings.editLinesMenuItem) },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_edit),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                onClick = {
                                                    isEditingSelected = true
                                                    showEditorMenu = false
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),
                                                modifier = Modifier.height(32.dp)
                                            )
                                            DropdownMenuItem(
                                                text = { Text(strings.printMenuItem) },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_print),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                onClick = {
                                                    val client =
                                                        clients.find { it.id == selectedBudget.clientId }
                                                    if (client != null) {
                                                        requireCompanyInfoThenGeneratePdf(
                                                            selectedBudget,
                                                            client,
                                                            openFolderInsteadOfFile = false
                                                        )
                                                    }
                                                    showEditorMenu = false
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),
                                                modifier = Modifier.height(32.dp)
                                            )
                                            DropdownMenuItem(
                                                text = { Text(strings.sendMenuItem) },
                                                leadingIcon = {
                                                    Icon(
                                                        painter = painterResource(Res.drawable.ic_mail),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                },
                                                onClick = {
                                                    val client =
                                                        clients.find { it.id == selectedBudget.clientId }
                                                    if (client != null) {
                                                        requireCompanyInfoThenGeneratePdf(
                                                            selectedBudget,
                                                            client,
                                                            openFolderInsteadOfFile = true
                                                        )
                                                    }
                                                    showEditorMenu = false
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),
                                                modifier = Modifier.height(32.dp)
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text(strings.markAsSentMenuItem) },
                                            leadingIcon = {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_send),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            onClick = {
                                                viewModel.updateStatus(selectedBudget.id, "sent")
                                                showEditorMenu = false
                                            },
                                            contentPadding = PaddingValues(
                                                horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                            ),
                                            modifier = Modifier.height(32.dp)
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.markAsAcceptedMenuItem) },
                                            leadingIcon = {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_check),
                                                    contentDescription = null,
                                                    tint = K34SemanticColors.success(),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            onClick = {
                                                viewModel.updateStatus(
                                                    selectedBudget.id, "accepted"
                                                )
                                                showEditorMenu = false
                                            },
                                            contentPadding = PaddingValues(
                                                horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                            ),
                                            modifier = Modifier.height(32.dp)
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.markAsRejectedMenuItem) },
                                            leadingIcon = {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_close),
                                                    contentDescription = null,
                                                    tint = K34SemanticColors.error(),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            onClick = {
                                                viewModel.updateStatus(
                                                    selectedBudget.id, "rejected"
                                                )
                                                showEditorMenu = false
                                            },
                                            contentPadding = PaddingValues(
                                                horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                            ),
                                            modifier = Modifier.height(32.dp)
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    strings.deleteBudgetMenuItem,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_delete),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            onClick = {
                                                confirmDeleteBudgetId = selectedBudget.id
                                                showEditorMenu = false
                                            }, contentPadding = PaddingValues(
                                                horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                            ), modifier = Modifier.height(32.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(K34Spacing.sm))
                        }

                        AnimatedContent(
                            targetState = panelKey,
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(
                                    initialScale = 0.97f, animationSpec = tween(220)
                                )) togetherWith fadeOut(tween(140))
                            },
                            label = "BudgetsPanel",
                        ) {
                            when {
                                showNewPresupuesto -> NewBudgetPanel(
                                    clients = clients,
                                    articles = articles,
                                    clientName = clientName,
                                    onClientNameChange = { clientName = it },
                                    clientNif = clientNif,
                                    onClientNifChange = { clientNif = it },
                                    clientAddress = clientAddress,
                                    onClientAddressChange = { clientAddress = it },
                                    lines = lines,
                                    totals = totals,
                                    newLineFields = newLineFields,
                                    onNewLineFieldsChange = { newLineFields = it },
                                    editingLine = editingLine,
                                    onEditLine = { line -> startEditingLine(line) },
                                    onAddLine = { line -> viewModel.addLine(line) },
                                    onUpdateLine = { line -> viewModel.updateLine(line); cancelEditingLine() },
                                    onCancelEditLine = { cancelEditingLine() },
                                    onRemoveLine = { id -> viewModel.removeLine(id) },
                                    note = newBudgetNote,
                                    onNoteChange = { newBudgetNote = it },
                                    onCancel = {
                                        showNewPresupuesto = false
                                        viewModel.clearSelection()
                                        resetNewBudgetFields()
                                    },
                                    onSave = {
                                        if (clientName.isNotBlank() && lines.isNotEmpty()) {
                                            scope.launch {
                                                val clientId = viewModel.repository.saveClient(
                                                    clientName, clientNif, clientAddress
                                                )
                                                viewModel.createBudget(
                                                    clientId, false, newBudgetNote
                                                ).join()
                                                showNewPresupuesto = false
                                                resetNewBudgetFields()
                                            }
                                        }
                                    },
                                    onSelectorClient = {

                                        showSelecClientDialog = true

                                    })

                                selectedBudget != null -> BudgetDetailPanel(
                                    budget = selectedBudget,
                                    client = selectedClient,
                                    articles = articles,
                                    lines = lines,
                                    totals = totals,
                                    isEditing = isEditingSelected,
                                    newLineFields = newLineFields,
                                    onNewLineFieldsChange = { newLineFields = it },
                                    editingLine = editingLine,
                                    onEditLine = { line -> startEditingLine(line) },
                                    onAddLine = { line -> viewModel.addLine(line) },
                                    onUpdateLine = { line -> viewModel.updateLine(line); cancelEditingLine() },
                                    onCancelEditLine = { cancelEditingLine() },
                                    onRemoveLine = { id -> viewModel.removeLine(id) },
                                    onCancelEdit = {
                                        isEditingSelected = false
                                        viewModel.selectBudget(selectedBudget.id)
                                        cancelEditingLine()
                                    },
                                    onSaveEdit = { note ->
                                        viewModel.saveEditedBudget(note)
                                        isEditingSelected = false
                                        cancelEditingLine()
                                    },
                                )

                                else -> EmptyState(
                                    icon = Res.drawable.ic_budgets,
                                    message = strings.selectOrCreateBudget,
                                )
                            }
                        }


                    }
                }
            }
        }

        SavingIndicator(
            isSaving = isSaving,
            modifier = Modifier.padding(K34Spacing.md),
        )
    }

    val budgetPendingDeletion = confirmDeleteBudgetId?.let { id -> budgets.find { it.id == id } }
    if (budgetPendingDeletion != null) {
        val client = clients.find { it.id == budgetPendingDeletion.clientId }
        ConfirmDialog(
            title = strings.deleteBudgetTitle,
            message = strings.deleteBudgetConfirm(client?.name ?: strings.unknownClientFallback),
            confirmText = strings.deleteConfirmButton,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteBudget(budgetPendingDeletion.id)
                confirmDeleteBudgetId = null
            },
            onCancel = { confirmDeleteBudgetId = null },
        )
    }

    if (showSelecClientDialog) {
        SearchableSelectionDialog(
            title = strings.selectClientTitle,
            items = clients,
            matches = { client, query ->
                client.name.contains(query, ignoreCase = true) || client.nif.contains(
                    query, ignoreCase = true
                )
            },
            searchPlaceholder = strings.searchByNameOrNifPlaceholder,
            emptyMessage = strings.noClientsYet,
            onConfirm = { client ->
                clientName = client.name
                clientNif = client.nif
                clientAddress = client.address
                showSelecClientDialog = false
            },
            onDismissRequest = { showSelecClientDialog = false },
        ) { client ->
            Column(modifier = Modifier.weight(1f)) {
                Text(client.name, style = MaterialTheme.typography.bodyMedium)
                if (client.nif.isNotBlank()) {
                    Text(
                        client.nif,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    if (showEditClientDialog) {
        SearchableSelectionDialog(
            title = strings.editClientsTitle,
            items = clients,
            matches = { client, query ->
                client.name.contains(query, ignoreCase = true) || client.nif.contains(
                    query, ignoreCase = true
                )
            },
            searchPlaceholder = strings.searchByNameOrNifPlaceholder,
            confirmText = strings.editConfirmButton,
            emptyMessage = strings.noClientsYet,
            onConfirm = { client ->
                editingClient = client
                showEditClientDialog = false
            },
            onDismissRequest = { showEditClientDialog = false },
        ) { client ->
            Column(modifier = Modifier.weight(1f)) {
                Text(client.name, style = MaterialTheme.typography.bodyMedium)
                if (client.nif.isNotBlank()) {
                    Text(
                        client.nif,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showNewClientDialog) {
        NewClientDialog(
            onDismissRequest = { showNewClientDialog = false },
            onSave = { name, nif, address ->
                scope.launch {
                    viewModel.repository.saveClient(name, nif, address)
                    showNewClientDialog = false
                }
            },
        )
    }

    val clientToEdit = editingClient
    if (clientToEdit != null) {
        ClientFormDialog(
            client = clientToEdit,
            onDismissRequest = { editingClient = null },
            onSave = { name, nif, address ->
                viewModel.updateClient(clientToEdit.id, name, nif, address)
                editingClient = null
            },
            onDelete = {
                clientPendingDeletion = clientToEdit
                editingClient = null
            },
        )
    }

    val clientToDelete = clientPendingDeletion
    if (clientToDelete != null) {
        ConfirmDialog(
            title = strings.deleteClientTitle,
            message = strings.deleteClientConfirm(clientToDelete.name),
            confirmText = strings.deleteConfirmButton,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteClient(clientToDelete.id)
                clientPendingDeletion = null
            },
            onCancel = { clientPendingDeletion = null },
        )
    }

    if (showEditArticlesDialog) {
        SearchableSelectionDialog(
            title = strings.editArticlesTitle,
            items = articles,
            matches = { article, query -> article.concept.contains(query, ignoreCase = true) },
            searchPlaceholder = strings.searchArticlesPlaceholder,
            confirmText = strings.editConfirmButton,
            emptyMessage = strings.noArticlesYet,
            onConfirm = { article ->
                editingArticle = article
                showEditArticlesDialog = false
            },
            onDismissRequest = { showEditArticlesDialog = false },
        ) { article ->
            Column(modifier = Modifier.weight(1f)) {
                Text(article.concept, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${article.unitPriceCents.formatAsCurrency()} · IVA ${article.vatPercentage}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showNewArticleDialog) {
        ArticleFormDialog(
            article = null,
            onDismissRequest = { showNewArticleDialog = false },
            onSave = { concept, description, unitPriceCents, vat ->
                scope.launch {
                    viewModel.repository.saveArticle(concept, description, unitPriceCents, vat)
                    showNewArticleDialog = false
                }
            },
            onDelete = null,
        )
    }

    val articleToEdit = editingArticle
    if (articleToEdit != null) {
        ArticleFormDialog(
            article = articleToEdit,
            onDismissRequest = { editingArticle = null },
            onSave = { concept, description, unitPriceCents, vat ->
                viewModel.updateArticle(articleToEdit.id, concept, description, unitPriceCents, vat)
                editingArticle = null
            },
            onDelete = {
                articlePendingDeletion = articleToEdit
                editingArticle = null
            },
        )
    }

    val articleToDelete = articlePendingDeletion
    if (articleToDelete != null) {
        ConfirmDialog(
            title = strings.deleteArticleTitle,
            message = strings.deleteArticleConfirm(articleToDelete.concept),
            confirmText = strings.deleteConfirmButton,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteArticle(articleToDelete.id)
                articlePendingDeletion = null
            },
            onCancel = { articlePendingDeletion = null },
        )
    }

    if (showCompanyInfoDialog) {
        CompanyInfoDialog(
            initialName = appSettings?.companyName ?: "",
            initialNif = appSettings?.companyNif ?: "",
            initialAddress = appSettings?.companyAddress ?: "",
            initialValidityDays = appSettings?.budgetValidityDays,
            onCancel = {
                showCompanyInfoDialog = false
                pendingPrintAction = null
            },
            onConfirm = { name, nif, address, validityDays ->
                settingsViewModel.updateCompanyInfo(name, nif, address)
                settingsViewModel.updateBudgetValidityDays(validityDays)
                showCompanyInfoDialog = false
                pendingPrintAction?.invoke(name, nif, address, validityDays)
                pendingPrintAction = null
            },
        )
    }
}

@Composable
private fun CompanyInfoDialog(
    initialName: String,
    initialNif: String,
    initialAddress: String,
    initialValidityDays: Int?,
    onCancel: () -> Unit,
    onConfirm: (name: String, nif: String, address: String, validityDays: Int?) -> Unit,
) {
    val strings = budgetsStrings()
    var name by remember { mutableStateOf(initialName) }
    var nif by remember { mutableStateOf(initialNif) }
    var address by remember { mutableStateOf(initialAddress) }
    var validityDaysText by remember { mutableStateOf(initialValidityDays?.toString() ?: "") }

    CutCornerDialog(
        title = strings.companyInfoTitle,
        onDismissRequest = onCancel,
        actions = {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            CutCornerButton(
                text = strings.saveAndContinueButton,
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, nif, address, validityDaysText.toIntOrNull()) },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        Text(
            strings.companyInfoExplanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
            placeholder = strings.nifPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = address,
            onValueChange = { address = it },
            placeholder = strings.addressPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = validityDaysText,
            onValueChange = { validityDaysText = it },
            placeholder = strings.validityDaysPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun NewClientDialog(
    onDismissRequest: () -> Unit,
    onSave: (name: String, nif: String, address: String) -> Unit,
) {
    val strings = budgetsStrings()
    var name by remember { mutableStateOf("") }
    var nif by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    CutCornerDialog(
        title = strings.newClientTitle,
        onDismissRequest = onDismissRequest,
        actions = {
            OutlinedButton(onClick = onDismissRequest, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            CutCornerButton(
                text = strings.saveButton,
                enabled = name.isNotBlank(),
                onClick = { onSave(name, nif, address) },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        BorderlessField(
            value = name,
            onValueChange = { name = it },
            placeholder = strings.clientNamePlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = nif,
            onValueChange = { nif = it },
            placeholder = strings.nifPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = address,
            onValueChange = { address = it },
            placeholder = strings.addressPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ClientFormDialog(
    client: Client,
    onDismissRequest: () -> Unit,
    onSave: (name: String, nif: String, address: String) -> Unit,
    onDelete: () -> Unit,
) {
    val strings = budgetsStrings()
    var name by remember(client.id) { mutableStateOf(client.name) }
    var nif by remember(client.id) { mutableStateOf(client.nif) }
    var address by remember(client.id) { mutableStateOf(client.address) }

    CutCornerDialog(
        title = strings.editClientTitle,
        onDismissRequest = onDismissRequest,
        actions = {
            OutlinedButton(onClick = onDismissRequest, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            CutCornerButton(
                text = strings.saveButton,
                enabled = name.isNotBlank(),
                onClick = { onSave(name, nif, address) },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        BorderlessField(
            value = name,
            onValueChange = { name = it },
            placeholder = strings.clientNamePlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = nif,
            onValueChange = { nif = it },
            placeholder = strings.nifPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = address,
            onValueChange = { address = it },
            placeholder = strings.addressPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(K34Spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onDelete),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
            Text(
                strings.deleteClientRow,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

// Alta y edición de un artículo del catálogo comparten los mismos campos, así
// que es un único diálogo: article == null -> alta (sin fila de eliminar),
// article != null -> edición (con fila de eliminar si onDelete no es null).
@Composable
private fun ArticleFormDialog(
    article: Article?,
    onDismissRequest: () -> Unit,
    onSave: (concept: String, description: String, unitPriceCents: Long, vatPercentage: Long) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val strings = budgetsStrings()
    var concept by remember(article?.id) { mutableStateOf(article?.concept ?: "") }
    var description by remember(article?.id) { mutableStateOf(article?.description ?: "") }
    var unitPriceText by remember(article?.id) { mutableStateOf(article?.unitPriceCents?.formatAsCurrency() ?: "") }
    var vatText by remember(article?.id) { mutableStateOf(article?.vatPercentage?.toString() ?: "21") }

    CutCornerDialog(
        title = if (article != null) strings.editArticleTitle else strings.newArticleTitle,
        onDismissRequest = onDismissRequest,
        actions = {
            OutlinedButton(onClick = onDismissRequest, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            CutCornerButton(
                text = strings.saveButton,
                enabled = concept.isNotBlank(),
                onClick = {
                    onSave(
                        concept,
                        description,
                        parseAmountToCents(unitPriceText) ?: 0,
                        vatText.toLongOrNull() ?: 21,
                    )
                },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        BorderlessField(
            value = concept,
            onValueChange = { concept = it },
            placeholder = strings.conceptPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = description,
            onValueChange = { description = it },
            placeholder = strings.descriptionPlaceholder,
            textStyle = MaterialTheme.typography.bodySmall,
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            BorderlessField(
                value = unitPriceText,
                onValueChange = { unitPriceText = it },
                placeholder = strings.pricePlaceholder,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            BorderlessField(
                value = vatText,
                onValueChange = { vatText = it },
                placeholder = strings.vatPlaceholder,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
        }
        if (onDelete != null) {
            Spacer(modifier = Modifier.height(K34Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onDelete),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_delete),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    strings.deleteArticleRow,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun NewBudgetPanel(
    clients: List<Client>,
    articles: List<Article>,
    clientName: String,
    onClientNameChange: (String) -> Unit,
    clientNif: String,
    onClientNifChange: (String) -> Unit,
    clientAddress: String,
    onClientAddressChange: (String) -> Unit,
    lines: List<BudgetLine>,
    totals: BudgetTotals,
    newLineFields: LineFormFields,
    onNewLineFieldsChange: (LineFormFields) -> Unit,
    editingLine: BudgetLine?,
    onEditLine: (BudgetLine) -> Unit,
    onAddLine: (BudgetLine) -> Unit,
    onUpdateLine: (BudgetLine) -> Unit,
    onCancelEditLine: () -> Unit,
    onRemoveLine: (Long) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onSelectorClient: () -> Unit,
) {
    val strings = budgetsStrings()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.lg),
    ) {
        Text(strings.newBudgetLabel, style = MaterialTheme.typography.headlineSmall)

        Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(strings.clientSectionLabel) {
                    IconButton(
                        onClick = onSelectorClient,
                        enabled = clients.isNotEmpty(),
                        modifier = Modifier.size(20.dp),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_search),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            BorderlessField(
                value = clientName,
                onValueChange = onClientNameChange,
                placeholder = strings.clientNamePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
            )
            BorderlessField(
                value = clientNif,
                onValueChange = onClientNifChange,
                placeholder = strings.nifPlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
            )
            BorderlessField(
                value = clientAddress,
                onValueChange = onClientAddressChange,
                placeholder = strings.addressPlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        HorizontalDivider()

        BudgetLinesSection(
            lines = lines,
            totals = totals,
            editable = true,
            onRemoveLine = onRemoveLine,
            onEditLine = onEditLine,
        )

        HorizontalDivider()

        AddLineForm(
            fields = newLineFields,
            onFieldsChange = onNewLineFieldsChange,
            editingLine = editingLine,
            articles = articles,
            onAdd = { line -> onAddLine(line) },
            onUpdate = { line -> onUpdateLine(line) },
            onCancelEdit = onCancelEditLine,
        )

        HorizontalDivider()

        Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
            SectionLabel(strings.noteSectionLabel) {}
            BorderlessField(
                value = note,
                onValueChange = onNoteChange,
                placeholder = strings.notePlaceholder,
                textStyle = MaterialTheme.typography.bodyMedium,
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            CutCornerButton(
                text = strings.saveBudgetButton,
                enabled = clientName.isNotBlank() && lines.isNotEmpty(),
                onClick = onSave,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BudgetDetailPanel(
    budget: Budget,
    client: Client?,
    articles: List<Article>,
    lines: List<BudgetLine>,
    totals: BudgetTotals,
    isEditing: Boolean,
    newLineFields: LineFormFields,
    onNewLineFieldsChange: (LineFormFields) -> Unit,
    editingLine: BudgetLine?,
    onEditLine: (BudgetLine) -> Unit,
    onAddLine: (BudgetLine) -> Unit,
    onUpdateLine: (BudgetLine) -> Unit,
    onCancelEditLine: () -> Unit,
    onRemoveLine: (Long) -> Unit,
    onCancelEdit: () -> Unit,
    onSaveEdit: (note: String) -> Unit,
) {
    // Se reinicia desde budget.note cada vez que empieza una edición (o cambia
    // el presupuesto seleccionado), para no arrastrar texto de una edición
    // anterior ya descartada.
    val strings = budgetsStrings()
    var noteText by remember(budget.id, isEditing) { mutableStateOf(budget.note) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
            SectionLabel(strings.clientSectionLabel) {}
            Text(
                client?.name ?: strings.noClient, style = MaterialTheme.typography.bodyMedium
            )
            if (client != null && client.nif.isNotBlank()) {
                Text(
                    client.nif,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (client != null && client.address.isNotBlank()) {
                Text(
                    client.address,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider()

        BudgetLinesSection(
            lines = lines,
            totals = totals,
            editable = isEditing,
            onRemoveLine = onRemoveLine,
            onEditLine = onEditLine,
        )

        if (isEditing) {
            HorizontalDivider()

            AddLineForm(
                fields = newLineFields,
                onFieldsChange = onNewLineFieldsChange,
                editingLine = editingLine,
                articles = articles,
                onAdd = { line -> onAddLine(line) },
                onUpdate = { line -> onUpdateLine(line) },
                onCancelEdit = onCancelEditLine,
            )

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
                SectionLabel(strings.noteSectionLabel) {}
                BorderlessField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = strings.notePlaceholder,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
            ) {
                OutlinedButton(onClick = onCancelEdit, modifier = Modifier.weight(1f)) {
                    Text(strings.cancelButton)
                }
                CutCornerButton(
                    text = strings.saveChangesButton,
                    onClick = { onSaveEdit(noteText) },
                    modifier = Modifier.weight(1f),
                )
            }
        } else if (budget.note.isNotBlank()) {
            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.xs)) {
                SectionLabel(strings.noteSectionLabel) {}
                Text(budget.note, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun BudgetLinesSection(
    lines: List<BudgetLine>,
    totals: BudgetTotals,
    editable: Boolean,
    onRemoveLine: (Long) -> Unit,
    onEditLine: (BudgetLine) -> Unit,
) {
    val strings = budgetsStrings()
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionLabel(strings.linesSectionLabel) {}
        if (lines.isEmpty()) {
            Text(
                strings.noLinesYet,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        lines.forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(line.concept, style = MaterialTheme.typography.bodyMedium)
                    if (line.description.isNotBlank()) {
                        Text(
                            line.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        strings.lineDetail(
                            line.quantity,
                            line.unitPriceCents.formatAsCurrency(),
                            line.vatPercentage,
                            line.witholdingPercentage,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    (line.quantity * line.unitPriceCents).formatAsCurrency(),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (editable) {
                    IconButton(onClick = { onEditLine(line) }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_edit),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onRemoveLine(line.id) }) {
                        Text("✕", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (lines.isNotEmpty()) {
            // Mismo cálculo que el PDF y la BD (BudgetMath). La retención se resta.
            val base = totals.baseCents
            val amount = totals.totalCents
            Column(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f))
                    .padding(K34Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(K34Spacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        strings.baseLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(base.formatAsCurrency(), style = MaterialTheme.typography.labelSmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        strings.vatLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        totals.vatCents.formatAsCurrency(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        strings.withholdingLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        (-totals.withholdingCents).formatAsCurrency(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        strings.totalLabel,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        amount.formatAsCurrency(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun AddLineForm(
    fields: LineFormFields,
    onFieldsChange: (LineFormFields) -> Unit,
    editingLine: BudgetLine?,
    articles: List<Article>,
    onAdd: (BudgetLine) -> Unit,
    onUpdate: (BudgetLine) -> Unit,
    onCancelEdit: () -> Unit,
) {
    val strings = budgetsStrings()
    var showArticlePicker by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        SectionLabel(if (editingLine != null) strings.editLineSectionLabel else strings.addLineSectionLabel) {
            // Solo al añadir (no al editar una línea ya puesta): elegir un
            // artículo del catálogo precarga concepto/descripción/precio/IVA —
            // así se reutilizan líneas ya usadas en otros presupuestos sin
            // volver a escribirlas.
            if (editingLine == null && articles.isNotEmpty()) {
                IconButton(
                    onClick = { showArticlePicker = true },
                    modifier = Modifier.size(20.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_search),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (showArticlePicker) {
            SearchableSelectionDialog(
                title = strings.selectArticleTitle,
                items = articles,
                matches = { article, query -> article.concept.contains(query, ignoreCase = true) },
                searchPlaceholder = strings.searchArticlesPlaceholder,
                emptyMessage = strings.noArticlesYet,
                onConfirm = { article ->
                    onFieldsChange(
                        fields.copy(
                            concept = article.concept,
                            description = article.description,
                            unitPrice = article.unitPriceCents.formatAsCurrency(),
                            vat = article.vatPercentage.toString(),
                        )
                    )
                    showArticlePicker = false
                },
                onDismissRequest = { showArticlePicker = false },
            ) { article ->
                Column(modifier = Modifier.weight(1f)) {
                    Text(article.concept, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${article.unitPriceCents.formatAsCurrency()} · IVA ${article.vatPercentage}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        BorderlessField(
            value = fields.concept,
            onValueChange = { onFieldsChange(fields.copy(concept = it)) },
            placeholder = strings.conceptPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        BorderlessField(
            value = fields.description,
            onValueChange = { onFieldsChange(fields.copy(description = it)) },
            placeholder = strings.descriptionPlaceholder,
            textStyle = MaterialTheme.typography.bodySmall,
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            BorderlessField(
                value = fields.quantity,
                onValueChange = { onFieldsChange(fields.copy(quantity = it)) },
                placeholder = strings.quantityPlaceholder,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            BorderlessField(
                value = fields.unitPrice,
                onValueChange = { onFieldsChange(fields.copy(unitPrice = it)) },
                placeholder = strings.pricePlaceholder,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            BorderlessField(
                value = fields.vat,
                onValueChange = { onFieldsChange(fields.copy(vat = it)) },
                placeholder = strings.vatPlaceholder,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            BorderlessField(
                value = fields.withholding,
                onValueChange = { onFieldsChange(fields.copy(withholding = it)) },
                placeholder = strings.withholdingPlaceholder,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm),
        ) {
            if (editingLine != null) {
                OutlinedButton(onClick = onCancelEdit, modifier = Modifier.weight(1f)) {
                    Text(strings.cancelButton)
                }
            }
            CutCornerButton(
                text = if (editingLine != null) strings.saveButton else strings.addLineButton,
                enabled = fields.concept.isNotBlank(),
                onClick = {
                    if (fields.concept.isNotBlank()) {
                        val quantity = fields.quantity.toLongOrNull() ?: 1
                        val unitPriceCents = parseAmountToCents(fields.unitPrice) ?: 0
                        val vatPercentage = fields.vat.toLongOrNull() ?: 21
                        val withholdingPercentage = BudgetMath.withholdingPercentFromInput(fields.withholding)
                        if (editingLine != null) {
                            onUpdate(
                                editingLine.copy(
                                    concept = fields.concept,
                                    description = fields.description,
                                    quantity = quantity,
                                    unitPriceCents = unitPriceCents,
                                    vatPercentage = vatPercentage,
                                    witholdingPercentage = withholdingPercentage,
                                )
                            )
                        } else {
                            onAdd(
                                BudgetLine(
                                    concept = fields.concept,
                                    description = fields.description,
                                    quantity = quantity,
                                    unitPriceCents = unitPriceCents,
                                    vatPercentage = vatPercentage,
                                    witholdingPercentage = withholdingPercentage,
                                    budgetId = 0,
                                    lineTotalCents = 0,
                                )
                            )
                        }
                        onFieldsChange(LineFormFields())
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier.height(32.dp).fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    listOf<Color>(
                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.75f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = K34Spacing.md),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,

                )
            Spacer(modifier = Modifier.width(K34Spacing.sm))
            Box(
                contentAlignment = Alignment.Center,
                content = content,
            )

        }

    }
}

/// Chip toggle para filtrar la lista de presupuestos por estado. Usa el mismo
/// statusColor() que el badge de BudgetDetailPanel y la lista, para que el
/// color del filtro se reconozca de un vistazo contra lo que filtra.
@Composable
private fun StatusFilterChip(
    label: String,
    status: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = statusColor(status)
    // La etiqueta va sobre el panel: "Enviado" en claro (ámbar) daba 3,6:1 y
    // "Rechazado" en oscuro 4,4:1; se ajustan a 4,5:1 sin perder el tono.
    val tint = if (checked) {
        readableOn(accentColor, listOf(MaterialTheme.colorScheme.surface))
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
        )
        Spacer(modifier = Modifier.height(K34Spacing.xs))
        CutCornerSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerSize = 6.dp,
            elevation = 0.dp,
            gradientColors = if (checked) {
                listOf(accentColor.copy(alpha = 0.15f))
            } else {
                listOf(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.3f))
            },
            borderColor = if (checked) accentColor else MaterialTheme.colorScheme.outlineVariant,
            borderWidth = 1.5.dp,
            contentPadding = K34Spacing.xs,
            contentAlignment = Alignment.Center,
            onClick = onToggle,
        ) {
            Box(
                modifier = Modifier.size(18.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_check),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

private fun statusLabel(status: String, strings: BudgetsStrings): String = when (status) {
    "sent" -> strings.statusSent
    "accepted" -> strings.statusAccepted
    "rejected" -> strings.statusRejected
    else -> strings.statusDraft
}

// "draft" queda en el color de texto muted por defecto (ni positivo ni
// negativo); "sent" en amarillo de aviso (a la espera de respuesta del
// cliente); "accepted"/"rejected" en verde/rojo semánticos.
@Composable
private fun statusColor(status: String): Color = when (status) {
    "sent" -> K34SemanticColors.warning()
    "accepted" -> K34SemanticColors.success()
    "rejected" -> K34SemanticColors.error()
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

private data class LineFormFields(
    val concept: String = "",
    val description: String = "",
    val quantity: String = "1",
    val unitPrice: String = "",
    val vat: String = "21",
    val withholding: String = "0",
)
