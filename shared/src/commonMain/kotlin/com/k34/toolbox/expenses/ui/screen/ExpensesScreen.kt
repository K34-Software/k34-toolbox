package com.k34.toolbox.expenses.ui.screen

import com.k34.toolbox.core.i18n.commonStrings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.k34.toolbox.core.components.BorderlessField
import com.k34.toolbox.core.components.ColorSwatchRow
import com.k34.toolbox.core.components.ConfirmDialog
import com.k34.toolbox.core.components.CutCornerButton
import com.k34.toolbox.core.components.CutCornerDialog
import com.k34.toolbox.core.components.CutCornerSurface
import com.k34.toolbox.core.components.EmptyState
import com.k34.toolbox.core.components.K34_CATEGORY_COLOR_OPTIONS
import com.k34.toolbox.core.components.SavingIndicator
import com.k34.toolbox.core.components.SelectableOptionRow
import com.k34.toolbox.core.components.fromHex
import com.k34.toolbox.core.designsystem.K34SemanticColors
import com.k34.toolbox.core.designsystem.K34Spacing
import com.k34.toolbox.core.designsystem.readableOn
import com.k34.toolbox.core.util.formatAsCurrency
import com.k34.toolbox.core.util.parseAmountToCents
import com.k34.toolbox.core.util.parseDateOnlyOrNull
import com.k34.toolbox.expenses.domain.model.Expense
import com.k34.toolbox.expenses.domain.model.ExpenseCategory
import com.k34.toolbox.expenses.i18n.ExpensesStrings
import com.k34.toolbox.expenses.i18n.expensesStrings
import com.k34.toolbox.expenses.ui.viewmodel.ExpensesPeriodType
import com.k34.toolbox.expenses.ui.viewmodel.ExpensesViewModel
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_arrow_left
import toolbox.shared.generated.resources.ic_arrow_right
import toolbox.shared.generated.resources.ic_check
import toolbox.shared.generated.resources.ic_close
import toolbox.shared.generated.resources.ic_delete
import toolbox.shared.generated.resources.ic_edit
import toolbox.shared.generated.resources.ic_expenses
import toolbox.shared.generated.resources.ic_menu_dots
import toolbox.shared.generated.resources.ic_plus
import toolbox.shared.generated.resources.ic_repeat
import toolbox.shared.generated.resources.ic_settings
import toolbox.shared.generated.resources.ic_tag
import toolbox.shared.generated.resources.ic_today
import toolbox.shared.generated.resources.ic_warning
import java.time.Month
import java.time.YearMonth
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Instant

/// Pantalla del módulo Gastos: lista a la izquierda, dashboard/detalle/creación a
/// la derecha — mismo layout de dos columnas que Notas y Presupuestos, mismos
/// componentes compartidos (EmptyState, CutCornerButton, SavingIndicator,
/// SelectableOptionRow) y mismas transiciones (AnimatedContent con crossfade).
@Composable
fun ExpensesScreen(viewModel: ExpensesViewModel = koinInject()) {
    val strings = expensesStrings()
    val categories by viewModel.categories.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val anchorMonth by viewModel.anchorMonth.collectAsState()
    val periodType by viewModel.periodType.collectAsState()
    val selectedExpenseId by viewModel.selectedExpenseId.collectAsState()
    val periodSummary by viewModel.periodSummary.collectAsState()
    val categoryTotals by viewModel.categoryTotals.collectAsState()
    val limitAlerts by viewModel.limitAlerts.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    var showNewExpense by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showDetailMenu by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var showManageCategoriesDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var categoryPendingDeletion by remember { mutableStateOf<ExpenseCategory?>(null) }
    var expensePendingDeletionId by remember { mutableStateOf<Long?>(null) }
    var query by remember { mutableStateOf("") }

    val selectedExpense = expenses.find { it.id == selectedExpenseId }

    val panelKey = when {
        showNewExpense -> "new"
        selectedExpense != null -> "detail-${selectedExpense.id}"
        else -> "dashboard"
    }

    val isSearching = query.isNotBlank()
    val visibleExpenses = if (isSearching) {
        expenses.filter { expense ->
            val categoryName = categories.find { it.id == expense.categoryId }?.name ?: ""
            expense.note.contains(query, ignoreCase = true) || categoryName.contains(
                query,
                ignoreCase = true
            )
        }
    } else {
        expenses
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize().padding(K34Spacing.md)) {
            // ========================================
            // Bloque 1: Lista de movimientos
            // ========================================
            Column(modifier = Modifier.fillMaxHeight().weight(1f)) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(horizontal = K34Spacing.md)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(28.dp),
                            clip = false
                        )
                        .clip(shape = RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(
                            (
                                    1.dp),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = K34Spacing.md),
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    Text(
                        text = strings.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                    Box {
                        IconButton(
                            onClick = { showHeaderMenu = true },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_plus),
                                contentDescription = strings.newContentDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showHeaderMenu,
                            onDismissRequest = { showHeaderMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.newExpenseMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_plus),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    viewModel.selectExpense(null)
                                    showNewExpense = true
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ),
                                modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.newCategoryMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_tag),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    editingCategory = null
                                    showNewCategoryDialog = true
                                    showHeaderMenu = false
                                },
                                contentPadding = PaddingValues(
                                    horizontal = K34Spacing.md, vertical = K34Spacing.sm
                                ),
                                modifier = Modifier.height(32.dp)
                            )
                            DropdownMenuItem(
                                text = { Text(strings.manageCategoriesMenuItem) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_settings),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    showManageCategoriesDialog = true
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
                    Column(modifier = Modifier.fillMaxSize().padding(K34Spacing.md)) {
                        BorderlessField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = strings.searchPlaceholder,
                            textStyle = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(K34Spacing.sm))

                        if (visibleExpenses.isEmpty()) {
                            EmptyState(
                                icon = Res.drawable.ic_expenses,
                                message = if (isSearching) strings.noResultsFor(query) else strings.noExpensesInPeriod,
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(K34Spacing.sm),
                        ) {
                            items(visibleExpenses, key = { it.id }) { expense ->
                                val category = categories.find { it.id == expense.categoryId }
                                SelectableOptionRow(
                                    isSelected = selectedExpenseId == expense.id && !showNewExpense,
                                    onClick = {
                                        showNewExpense = false
                                        viewModel.selectExpense(expense.id)
                                    },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(
                                                Color.fromHex(
                                                    category?.colorHex ?: "888888"
                                                ), CircleShape
                                            ),
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f)
                                            .padding(start = K34Spacing.sm)
                                    ) {
                                        Text(
                                            category?.name ?: strings.noCategory,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            softWrap = false

                                        )
                                        if (expense.frequency != "once") {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    "${instantToDateString(expense.date)} ·",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    softWrap = false
                                                )
                                                Icon(
                                                    painter = painterResource(Res.drawable.ic_repeat),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Text(
                                                    strings.frequencyLabel(expense.frequency),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    softWrap = false
                                                )
                                            }
                                        } else {
                                            Text(
                                                instantToDateString(expense.date),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    val signedCents =
                                        if (expense.type == "income") expense.amountCents else -expense.amountCents
                                    Text(
                                        signedCents.formatAsCurrency(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (expense.type == "income") K34SemanticColors.success() else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(K34Spacing.md))

            // ========================================
            // Bloque 2: dashboard / crear / ver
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
                        if (selectedExpense != null && !showNewExpense) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(40.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                val typeLabel =
                                    if (selectedExpense.type == "income") strings.incomeLabel else strings.expenseLabel
                                Text(
                                    "$typeLabel · ${selectedExpense.amountCents.formatAsCurrency()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = false,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box {
                                        IconButton(
                                            onClick = { showDetailMenu = true },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_menu_dots),
                                                contentDescription = strings.expenseMenuContentDescription,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = showDetailMenu,
                                            onDismissRequest = { showDetailMenu = false },
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        strings.deleteExpenseMenuItem,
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
                                                    expensePendingDeletionId = selectedExpense.id
                                                    showDetailMenu = false
                                                },
                                                contentPadding = PaddingValues(
                                                    horizontal = K34Spacing.md,
                                                    vertical = K34Spacing.sm
                                                ),

                                                modifier = Modifier.height(32.dp)
                                            )

                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.selectExpense(null) },
                                        modifier = Modifier.size(20.dp)
                                    ) {

                                        Icon(
                                            painter = painterResource(Res.drawable.ic_close),
                                            contentDescription = commonStrings().close,
                                            modifier = Modifier.size(18.dp)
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
                                    initialScale = 0.97f,
                                    animationSpec = tween(220)
                                )) togetherWith
                                        fadeOut(tween(140))
                            },
                            label = "ExpensesPanel",
                        ) {
                            when {
                                showNewExpense -> NewExpensePanel(
                                    strings = strings,
                                    categories = categories,
                                    onCancel = { showNewExpense = false },
                                    onSave = { categoryId, type, amountCents, date, note, frequency ->
                                        viewModel.saveExpense(
                                            0L,
                                            categoryId,
                                            type,
                                            amountCents,
                                            date,
                                            note,
                                            frequency,
                                            null
                                        )
                                        showNewExpense = false
                                    },
                                    newCategory = { showNewCategoryDialog = true }
                                )

                                selectedExpense != null -> ExpenseDetailPanel(
                                    strings = strings,
                                    expense = selectedExpense,
                                    categories = categories,
                                    onSave = { categoryId, type, amountCents, date, note, frequency ->
                                        viewModel.saveExpense(
                                            selectedExpense.id,
                                            categoryId,
                                            type,
                                            amountCents,
                                            date,
                                            note,
                                            frequency,
                                            selectedExpense.recurrenceGroupId,
                                        )
                                    },
                                    newCategory = { showNewCategoryDialog = true }
                                )

                                else -> ExpensesDashboardPanel(
                                    strings = strings,
                                    anchorMonth = anchorMonth,
                                    periodType = periodType,
                                    onSelectPeriodType = viewModel::selectPeriodType,
                                    onPreviousPeriod = viewModel::previousPeriod,
                                    onNextPeriod = viewModel::nextPeriod,
                                    onToday = viewModel::goToCurrentPeriod,
                                    summary = periodSummary,
                                    categories = categories,
                                    categoryTotals = categoryTotals,
                                    limitAlerts = limitAlerts,
                                    hasExpenses = expenses.isNotEmpty(),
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

    if (showNewCategoryDialog) {
        CategoryFormDialog(
            strings = strings,
            existing = editingCategory,
            onDismissRequest = {
                showNewCategoryDialog = false
                editingCategory = null
            },
            onSave = { name, colorHex, monthlyLimitCents ->
                val current = editingCategory
                if (current == null) {
                    viewModel.saveCategory(name, colorHex, monthlyLimitCents)
                } else {
                    viewModel.updateCategory(current.id, name, colorHex, monthlyLimitCents)
                }
                showNewCategoryDialog = false
                editingCategory = null
            },
        )
    }

    if (showManageCategoriesDialog) {
        ManageCategoriesDialog(
            strings = strings,
            categories = categories,
            onDismissRequest = { showManageCategoriesDialog = false },
            onEdit = { category ->
                editingCategory = category
                showManageCategoriesDialog = false
                showNewCategoryDialog = true
            },
            onDelete = { category -> categoryPendingDeletion = category },
        )
    }

    val categoryToDelete = categoryPendingDeletion
    if (categoryToDelete != null) {
        ConfirmDialog(
            title = strings.deleteCategoryDialogTitle,
            message = strings.deleteCategoryDialogMessage(categoryToDelete.name),
            confirmText = strings.deleteConfirm,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteCategory(categoryToDelete.id)
                categoryPendingDeletion = null
            },
            onCancel = { categoryPendingDeletion = null },
        )
    }

    val expenseIdToDelete = expensePendingDeletionId
    if (expenseIdToDelete != null) {
        ConfirmDialog(
            title = strings.deleteExpenseDialogTitle,
            message = strings.deleteExpenseDialogMessage,
            confirmText = strings.deleteConfirm,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteExpense(expenseIdToDelete)
                expensePendingDeletionId = null
            },
            onCancel = { expensePendingDeletionId = null },
        )
    }
}

@Composable
private fun ExpensesDashboardPanel(
    strings: ExpensesStrings,
    anchorMonth: YearMonth,
    periodType: ExpensesPeriodType,
    onSelectPeriodType: (ExpensesPeriodType) -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onToday: () -> Unit,
    summary: Triple<Long, Long, Long>,
    categories: List<ExpenseCategory>,
    categoryTotals: Map<Long, Long>,
    limitAlerts: List<ExpenseCategory>,
    hasExpenses: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            listOf(
                ExpensesPeriodType.MONTH to strings.periodMonth,
                ExpensesPeriodType.QUARTER to strings.periodQuarter,
                ExpensesPeriodType.YEAR to strings.periodYear,
            ).forEach { (type, label) ->
                SelectorCutCorner(
                    label = label,
                    checked = periodType == type,
                    onToggle = { onSelectPeriodType(type) },
                    modifier = Modifier.weight(1f)
                )

            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onPreviousPeriod) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_left),
                    contentDescription = strings.previousPeriodContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                periodLabel(strings, anchorMonth, periodType),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            IconButton(onClick = onToday) {
                Icon(
                    painter = painterResource(Res.drawable.ic_today),
                    contentDescription = strings.goToCurrentPeriodContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            IconButton(onClick = onNextPeriod) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_right),
                    contentDescription = strings.nextPeriodContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        val (income, expense, balance) = summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.md)
        ) {
            SummaryStat(strings.incomesStat, income, modifier = Modifier.weight(1f))
            SummaryStat(strings.expensesStat, expense, modifier = Modifier.weight(1f))
            SummaryStat(
                strings.balanceStat,
                balance,
                modifier = Modifier.weight(1f),
                valueColor = if (balance >= 0) K34SemanticColors.success() else K34SemanticColors.warning(),
            )
        }

        HorizontalDivider()

        if (!hasExpenses) {
            EmptyState(icon = Res.drawable.ic_expenses, message = strings.noExpensesInPeriod)
        } else {
            IncomeVsExpenseComparison(
                strings = strings,
                incomeCents = income,
                expenseCents = expense,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(K34Spacing.sm))

            SectionLabel(strings.expensesByCategory)
            ExpenseCategoryBreakdown(
                categories = categories,
                categoryTotals = categoryTotals,
                emptyMessage = strings.noCategorizedExpenses,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (limitAlerts.isNotEmpty()) {
            HorizontalDivider()
            SectionLabel(strings.alertsSection)
            limitAlerts.forEach { category ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(K34Spacing.xs),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_warning),
                        contentDescription = null,
                        tint = K34SemanticColors.warning(),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        strings.limitAlertMessage(
                            category.name,
                            category.monthlyLimitCents.formatAsCurrency()
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = K34SemanticColors.warning(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    cents: Long,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            cents.formatAsCurrency(),
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
        )
    }
}

/// Comparativa directa ingresos/gastos del periodo, con el importe escrito
/// junto a cada barra (sin leyenda aparte). La fracción de cada barra es
/// relativa al MAYOR de los dos totales (no a su suma) para que se lea de
/// inmediato cuál de los dos es más grande y por cuánto — la misma lógica de
/// comparación que ya usaba el gráfico anterior, pero ahora entre solo dos
/// valores, no entre categorías. Rediseño Día 9 (ver diagnóstico completo en
/// el mensaje que motivó este cambio): el gráfico vertical previo era casi
/// invisible en tema claro (los 10 colores de K34_CATEGORY_COLOR_OPTIONS
/// tenían 1.3:1–2.8:1 de contraste contra el fondo blanco, muy por debajo del
/// mínimo de 3:1 para elementos gráficos) — ver ExpenseCategoryBreakdown más
/// abajo para el arreglo del contraste en sí.
@Composable
private fun IncomeVsExpenseComparison(
    strings: ExpensesStrings,
    incomeCents: Long,
    expenseCents: Long,
    modifier: Modifier = Modifier,
) {
    val maxCents = maxOf(incomeCents, expenseCents, 1L).toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        ComparisonBarRow(
            strings.incomesStat,
            incomeCents,
            incomeCents / maxCents,
            K34SemanticColors.success(),
            trackColor
        )
        ComparisonBarRow(
            strings.expensesStat,
            expenseCents,
            expenseCents / maxCents,
            K34SemanticColors.warning(),
            trackColor
        )
    }
}

@Composable
private fun ComparisonBarRow(
    label: String,
    cents: Long,
    rawFraction: Float,
    color: Color,
    trackColor: Color
) {
    // Spring críticamente amortiguado (sin rebote): al cambiar de periodo la
    // barra se desliza a su nuevo largo en vez de saltar de golpe, pero sin
    // overshoot — no hay gesto del usuario detrás de este cambio, así que un
    // rebote se sentiría injustificado (ver /apple-design, "Behavior over
    // animation": rebote solo cuando el gesto en sí trae momentum).
    val fraction by animateFloatAsState(
        targetValue = if (cents > 0) rawFraction.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "comparisonFraction",
    )

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                cents.formatAsCurrency(),
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
            )
        }
        Spacer(modifier = Modifier.height(K34Spacing.xs))
        Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            drawRoundRect(color = trackColor, cornerRadius = corner)
            if (fraction > 0f) {
                drawRoundRect(
                    color = color,
                    size = Size(width = size.width * fraction, height = size.height),
                    cornerRadius = corner
                )
            }
        }
    }
}

/// Desglose por categoría en barras horizontales (una fila por categoría) en
/// vez de barras verticales apretadas en una Row: cada fila lleva su propio
/// nombre + importe + porcentaje explícitos, así que no depende de comparar
/// alturas pequeñas a ojo ni compite por ancho cuando hay muchas categorías.
@Composable
private fun ExpenseCategoryBreakdown(
    categories: List<ExpenseCategory>,
    categoryTotals: Map<Long, Long>,
    emptyMessage: String,
    modifier: Modifier = Modifier,
) {
    val entries = categories.mapNotNull { category ->
        val total = categoryTotals[category.id] ?: 0L
        if (total > 0) category to total else null
    }.sortedByDescending { it.second }

    if (entries.isEmpty()) {
        Text(
            emptyMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val grandTotal = entries.sumOf { it.second }.toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(K34Spacing.sm)) {
        entries.forEach { (category, total) ->
            CategoryBreakdownRow(category, total, grandTotal, trackColor)
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    category: ExpenseCategory,
    total: Long,
    grandTotal: Float,
    trackColor: Color
) {
    val rawFraction = (total / grandTotal).coerceIn(0f, 1f)
    // Piso de visibilidad del 2%: sin él, una categoría de 5€ junto a otra de
    // 500€ (fracción real ~0,7%) rendiría una barra de menos de 1px, invisible
    // en la práctica. El número de porcentaje mostrado sigue siendo el real
    // (sin piso) — solo el ANCHO dibujado tiene un mínimo, la cifra no miente.
    val visualFraction by animateFloatAsState(
        targetValue = rawFraction.coerceAtLeast(0.02f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "categoryFraction",
    )
    val barColor = Color.fromHex(category.colorHex)
    val percentage = (rawFraction * 100).roundToInt()

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.size(10.dp).background(barColor, CircleShape))
        Spacer(modifier = Modifier.width(K34Spacing.sm))
        Text(
            category.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            modifier = Modifier.weight(0.8f),
        )
        Spacer(modifier = Modifier.width(K34Spacing.sm))
        Canvas(modifier = Modifier.weight(1.4f).height(16.dp)) {
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            drawRoundRect(color = trackColor, cornerRadius = corner)
            drawRoundRect(
                color = barColor,
                size = Size(width = size.width * visualFraction, height = size.height),
                cornerRadius = corner
            )
        }
        Spacer(modifier = Modifier.width(K34Spacing.sm))
        Text(
            "${total.formatAsCurrency()} · $percentage%",
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun NewExpensePanel(
    strings: ExpensesStrings,
    categories: List<ExpenseCategory>,
    onCancel: () -> Unit,
    onSave: (categoryId: Long, type: String, amountCents: Long, date: Instant, note: String, frequency: String) -> Unit,
    newCategory: () -> Unit
) {
    var type by remember { mutableStateOf("expense") }
    var selectedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.id) }
    var amountText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(todayDateString()) }
    var note by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("once") }

    val amountCents = parseAmountToCents(amountText)
    val parsedDate = parseDateOnlyOrNull(dateText)
    val canSave =
        selectedCategoryId != null && amountCents != null && amountCents > 0 && parsedDate != null

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.md),
    ) {
        Text(strings.newExpenseMenuItem, style = MaterialTheme.typography.headlineSmall)

        ExpenseFormBody(
            strings = strings,
            categories = categories,
            type = type,
            onTypeChange = { type = it },
            selectedCategoryId = selectedCategoryId,
            onCategorySelect = { selectedCategoryId = it },
            amountText = amountText,
            onAmountChange = { amountText = it },
            dateText = dateText,
            onDateChange = { dateText = it },
            note = note,
            onNoteChange = { note = it },
            frequency = frequency,
            onFrequencyChange = { frequency = it },
            newCategory = {
                newCategory()
            }
        )

        Spacer(modifier = Modifier.height(K34Spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
        ) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(strings.cancel)
            }
            CutCornerButton(
                text = strings.save,
                enabled = canSave,
                onClick = {
                    if (canSave) {
                        onSave(selectedCategoryId!!, type, amountCents, parsedDate, note, frequency)
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ExpenseDetailPanel(
    strings: ExpensesStrings,
    expense: Expense,
    categories: List<ExpenseCategory>,
    onSave: (categoryId: Long, type: String, amountCents: Long, date: Instant, note: String, frequency: String) -> Unit,
    newCategory: () -> Unit
) {
    var type by remember(expense.id) { mutableStateOf(expense.type) }
    var selectedCategoryId by remember(expense.id) { mutableStateOf<Long?>(expense.categoryId) }
    var amountText by remember(expense.id) {
        mutableStateOf(
            expense.amountCents.formatAsCurrency().removeSuffix(" €")
        )
    }
    var dateText by remember(expense.id) { mutableStateOf(instantToDateString(expense.date)) }
    var note by remember(expense.id) { mutableStateOf(expense.note) }
    var frequency by remember(expense.id) { mutableStateOf(expense.frequency) }

    val amountCents = parseAmountToCents(amountText)
    val parsedDate = parseDateOnlyOrNull(dateText)
    val canSave =
        selectedCategoryId != null && amountCents != null && amountCents > 0 && parsedDate != null

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(K34Spacing.md),
    ) {
        ExpenseFormBody(
            strings = strings,
            categories = categories,
            type = type,
            onTypeChange = { type = it },
            selectedCategoryId = selectedCategoryId,
            onCategorySelect = { selectedCategoryId = it },
            amountText = amountText,
            onAmountChange = { amountText = it },
            dateText = dateText,
            onDateChange = { dateText = it },
            note = note,
            onNoteChange = { note = it },
            frequency = frequency,
            onFrequencyChange = { frequency = it },
            newCategory = {
                newCategory()
            }
        )

        Spacer(modifier = Modifier.height(K34Spacing.sm))

        CutCornerButton(
            text = strings.saveChanges,
            enabled = canSave,
            onClick = {
                if (canSave) {
                    onSave(selectedCategoryId!!, type, amountCents, parsedDate, note, frequency)
                }
            },
        )
    }
}

@Composable
private fun ExpenseFormBody(
    strings: ExpensesStrings,
    categories: List<ExpenseCategory>,
    type: String,
    onTypeChange: (String) -> Unit,
    selectedCategoryId: Long?,
    onCategorySelect: (Long) -> Unit,
    amountText: String,
    onAmountChange: (String) -> Unit,
    dateText: String,
    onDateChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    frequency: String,
    onFrequencyChange: (String) -> Unit,
    newCategory: () -> Unit
) {
    SectionLabel(strings.typeSectionLabel)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
    ) {
        SelectableOptionRow(
            isSelected = type == "expense",
            onClick = { onTypeChange("expense") },
            modifier = Modifier.weight(1f),
        ) {
            Text(strings.expenseLabel, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }
        SelectableOptionRow(
            isSelected = type == "income",
            onClick = { onTypeChange("income") },
            modifier = Modifier.weight(1f),
        ) {
            Text(strings.incomeLabel, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }
    }

    SectionLabel(strings.frequencySectionLabel)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(K34Spacing.sm)
    ) {
        listOf(
            "once" to strings.frequencyOnce,
            "monthly" to strings.frequencyMonthly,
            "quarterly" to strings.frequencyQuarterly,
            "yearly" to strings.frequencyYearly,
        ).forEach { (value, label) ->
            SelectableOptionRow(
                isSelected = frequency == value,
                onClick = { onFrequencyChange(value) },
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    SectionLabel(strings.categorySectionLabel)
    if (categories.isEmpty()) {

        Text(
            strings.addCategoryInline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable(true, onClick = {
                newCategory()

            })
        )
    } else {
        categories.forEach { category ->
            val isSelected = selectedCategoryId == category.id
            SelectableOptionRow(
                isSelected = isSelected,
                onClick = { onCategorySelect(category.id) }) {
                Box(
                    modifier = Modifier
                        .padding(end = K34Spacing.sm)
                        .background(Color.fromHex(category.colorHex), RoundedCornerShape(4.dp))
                        .padding(4.dp),
                )
                Text(
                    category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Text(
            strings.addCategoryInline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable(true, onClick = {
                newCategory()

            })
        )


    }

    SectionLabel(strings.amountSectionLabel)
    BorderlessField(
        value = amountText,
        onValueChange = onAmountChange,
        placeholder = strings.amountPlaceholder,
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth(),
    )

    SectionLabel(strings.dateSectionLabel)
    BorderlessField(
        value = dateText,
        onValueChange = onDateChange,
        placeholder = strings.datePlaceholder,
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth(),
    )

    SectionLabel(strings.noteSectionLabel)
    BorderlessField(
        value = note,
        onValueChange = onNoteChange,
        placeholder = strings.notePlaceholder,
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CategoryFormDialog(
    strings: ExpensesStrings,
    existing: ExpenseCategory?,
    onDismissRequest: () -> Unit,
    onSave: (name: String, colorHex: String, monthlyLimitCents: Long) -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var colorHex by remember {
        mutableStateOf(
            existing?.colorHex?.removePrefix("#") ?: K34_CATEGORY_COLOR_OPTIONS.first()
        )
    }
    var limitText by remember {
        mutableStateOf(
            existing?.monthlyLimitCents?.takeIf { it > 0 }?.formatAsCurrency()?.removeSuffix(" €")
                ?: "",
        )
    }

    CutCornerDialog(
        title = if (existing != null) strings.editCategoryTitle else strings.newCategoryTitle,
        onDismissRequest = onDismissRequest,
        actions = {
            OutlinedButton(onClick = onDismissRequest, modifier = Modifier.weight(1f)) {
                Text(strings.cancel)
            }
            CutCornerButton(
                text = strings.save,
                enabled = name.isNotBlank(),
                onClick = {
                    val limitCents = parseAmountToCents(limitText) ?: 0L
                    onSave(name, colorHex, limitCents)
                },
                modifier = Modifier.weight(1f),
            )
        },
    ) {
        BorderlessField(
            value = name,
            onValueChange = { name = it },
            placeholder = strings.categoryNamePlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        SectionLabel(strings.colorSectionLabel)
        ColorSwatchRow(
            colorOptions = K34_CATEGORY_COLOR_OPTIONS,
            selectedColor = colorHex,
            onColorSelected = { colorHex = it },
        )
        SectionLabel(strings.monthlyLimitSectionLabel)
        BorderlessField(
            value = limitText,
            onValueChange = { limitText = it },
            placeholder = strings.monthlyLimitPlaceholder,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ManageCategoriesDialog(
    strings: ExpensesStrings,
    categories: List<ExpenseCategory>,
    onDismissRequest: () -> Unit,
    onEdit: (ExpenseCategory) -> Unit,
    onDelete: (ExpenseCategory) -> Unit,
) {
    CutCornerDialog(
        title = strings.manageCategoriesTitle,
        onDismissRequest = onDismissRequest,
    ) {
        if (categories.isEmpty()) {
            EmptyState(icon = Res.drawable.ic_expenses, message = strings.noCategoriesYet)
        } else {
            categories.forEach { category ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = K34Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color.fromHex(category.colorHex), CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f).padding(start = K34Spacing.sm)) {
                        Text(category.name, style = MaterialTheme.typography.bodyMedium)
                        if (category.monthlyLimitCents > 0) {
                            Text(
                                strings.categoryLimitLabel(category.monthlyLimitCents.formatAsCurrency()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = { onEdit(category) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_edit),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { onDelete(category) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_close),
                            contentDescription = commonStrings().close,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun SectionLabel(text: String, content: @Composable BoxScope.() -> Unit = {}) {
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

private fun instantToDateString(instant: Instant): String =
    instant.toLocalDateTime(TimeZone.UTC).date.toString()

private fun todayDateString(): String =
    Clock.System.now().toLocalDateTime(TimeZone.UTC).date.toString()

private fun periodLabel(
    strings: ExpensesStrings,
    anchorMonth: YearMonth,
    periodType: ExpensesPeriodType
): String = when (periodType) {
    ExpensesPeriodType.MONTH -> "${monthName(strings, anchorMonth.month)} ${anchorMonth.year}"
    ExpensesPeriodType.QUARTER -> {
        val quarter = (anchorMonth.monthValue - 1) / 3 + 1
        "${strings.quarterAbbreviation}$quarter ${anchorMonth.year}"
    }

    ExpensesPeriodType.YEAR -> "${anchorMonth.year}"
}

private fun monthName(strings: ExpensesStrings, month: Month): String =
    strings.monthNames[month.value - 1]


@Composable
private fun SelectorCutCorner(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    // Antes era colorScheme.outline, un cian al 15-18 % de alfa: la pestaña
    // seleccionada se leía peor (1,3:1) que las demás. Ahora el acento es primary
    // y el texto se ajusta a 4,5:1 sobre el relleno seleccionado.
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val surface = MaterialTheme.colorScheme.surface
    val tint = if (checked) {
        readableOn(accentColor, listOf(accentColor.copy(alpha = 0.15f).compositeOver(surface)))
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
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
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                )

            }
        }
    }
}
