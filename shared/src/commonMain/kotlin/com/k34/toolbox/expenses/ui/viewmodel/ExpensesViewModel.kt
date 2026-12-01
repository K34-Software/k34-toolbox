package com.k34.toolbox.expenses.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k34.toolbox.expenses.domain.model.Expense
import com.k34.toolbox.expenses.domain.model.ExpenseCategory
import com.k34.toolbox.expenses.domain.repository.ExpensesRepository
import com.k34.toolbox.expenses.domain.usecase.CheckBudgetLimitAlerts
import com.k34.toolbox.expenses.domain.usecase.GetMonthlySummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.time.Instant
import java.time.YearMonth

/// Granularidad del periodo mostrado en el dashboard. El "ancla" (anchorMonth
/// en el ViewModel) sigue siendo siempre un mes concreto — Trimestre/Año se
/// calculan a partir de ese mes ancla (el trimestre o año que lo contiene), así
/// que cambiar de tipo de vista no pierde la posición actual.
enum class ExpensesPeriodType { MONTH, QUARTER, YEAR }

class ExpensesViewModel(
    private val repository: ExpensesRepository,
    private val getMonthlySummary: GetMonthlySummary,
    private val checkBudgetLimitAlerts: CheckBudgetLimitAlerts,
) : ViewModel() {

    init {
        // Al abrir el módulo, pone al día las series recurrentes (genera las
        // instancias que deberían haberse creado desde la última vez que se
        // abrió la app). Idempotente, ver ExpensesRepositoryImpl.generateDueRecurrences.
        viewModelScope.launch { repository.generateDueRecurrences() }
    }

    val categories: StateFlow<List<ExpenseCategory>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _anchorMonth = MutableStateFlow(YearMonth.now())
    val anchorMonth: StateFlow<YearMonth> = _anchorMonth.asStateFlow()

    private val _periodType = MutableStateFlow(ExpensesPeriodType.MONTH)
    val periodType: StateFlow<ExpensesPeriodType> = _periodType.asStateFlow()

    // Movimientos del periodo seleccionado, reactivos de verdad: cambiar de
    // periodo (mes/tipo de vista) cancela la consulta anterior y arranca una
    // nueva (flatMapLatest), y observeExpensesBetween ya reconsulta sola tras
    // cada escritura.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val expenses: StateFlow<List<Expense>> = combine(_anchorMonth, _periodType) { anchor, type -> anchor to type }
        .flatMapLatest { (anchor, type) ->
            val (from, to) = periodRange(anchor, type)
            repository.observeExpensesBetween(from, to)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val periodSummary: StateFlow<Triple<Long, Long, Long>> = expenses
        .map { getMonthlySummary(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Triple(0L, 0L, 0L))

    // Suma de gastos (no ingresos) por categoría del periodo — para el gráfico
    // de barras. Derivada de `expenses` en memoria en vez de volver a consultar la
    // BD (sumByCategoryBetween), para que quede garantizado en sincronía con la
    // misma lista reactiva que ya ve la pantalla.
    val categoryTotals: StateFlow<Map<Long, Long>> = expenses
        .map { list ->
            list.filter { it.type == "expense" }
                .groupBy { it.categoryId }
                .mapValues { (_, group) -> group.sumOf { it.amountCents } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // El aviso de límite es siempre mensual (monthlyLimitCents), así que se
    // calcula sobre el mes ancla en solitario — nunca sobre `categoryTotals`,
    // que en vista Trimestre/Año suma 3 o 12 meses y compararía ese total
    // contra un límite pensado para un solo mes.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val anchorMonthExpenses: StateFlow<List<Expense>> = _anchorMonth
        .flatMapLatest { anchor ->
            val next = anchor.plusMonths(1)
            repository.observeExpensesBetween(
                startOfMonth(anchor.year, anchor.monthValue),
                startOfMonth(next.year, next.monthValue),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val anchorMonthCategoryTotals: StateFlow<Map<Long, Long>> = anchorMonthExpenses
        .map { list ->
            list.filter { it.type == "expense" }
                .groupBy { it.categoryId }
                .mapValues { (_, group) -> group.sumOf { it.amountCents } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val limitAlerts: StateFlow<List<ExpenseCategory>> = combine(categories, anchorMonthCategoryTotals) { cats, totals ->
        checkBudgetLimitAlerts(cats, totals)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedExpenseId = MutableStateFlow<Long?>(null)
    val selectedExpenseId: StateFlow<Long?> = _selectedExpenseId.asStateFlow()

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

    private fun startOfMonth(year: Int, month: Int): Instant =
        LocalDate(year, month, 1).atStartOfDayIn(TimeZone.UTC)

    private fun periodRange(anchor: YearMonth, type: ExpensesPeriodType): Pair<Instant, Instant> {
        return when (type) {
            ExpensesPeriodType.MONTH -> {
                val next = anchor.plusMonths(1)
                startOfMonth(anchor.year, anchor.monthValue) to startOfMonth(next.year, next.monthValue)
            }
            ExpensesPeriodType.QUARTER -> {
                val quarterStartMonth = ((anchor.monthValue - 1) / 3) * 3 + 1
                val quarterEndAnchor = YearMonth.of(anchor.year, quarterStartMonth).plusMonths(3)
                startOfMonth(anchor.year, quarterStartMonth) to
                    startOfMonth(quarterEndAnchor.year, quarterEndAnchor.monthValue)
            }
            ExpensesPeriodType.YEAR -> {
                startOfMonth(anchor.year, 1) to startOfMonth(anchor.year + 1, 1)
            }
        }
    }

    private fun stepPeriod(direction: Long) {
        _anchorMonth.value = when (_periodType.value) {
            ExpensesPeriodType.MONTH -> _anchorMonth.value.plusMonths(direction)
            ExpensesPeriodType.QUARTER -> _anchorMonth.value.plusMonths(direction * 3)
            ExpensesPeriodType.YEAR -> _anchorMonth.value.plusYears(direction)
        }
        _selectedExpenseId.value = null
    }

    fun previousPeriod() = stepPeriod(-1)

    fun nextPeriod() = stepPeriod(1)

    fun goToCurrentPeriod() {
        _anchorMonth.value = YearMonth.now()
        _selectedExpenseId.value = null
    }

    fun selectPeriodType(type: ExpensesPeriodType) {
        _periodType.value = type
    }

    fun selectExpense(id: Long?) {
        _selectedExpenseId.value = id
    }

    // Guarda (crea o actualiza) y deja el movimiento seleccionado — pasa a modo
    // "ver" tras crear uno nuevo, igual que BudgetsViewModel.createBudget.
    fun saveExpense(
        id: Long,
        categoryId: Long,
        type: String,
        amountCents: Long,
        date: Instant,
        note: String,
        frequency: String,
        recurrenceGroupId: Long?,
    ): Job = launchSaving {
        val expense = Expense(
            id = id,
            categoryId = categoryId,
            type = type,
            amountCents = amountCents,
            date = date,
            note = note,
            frequency = frequency,
            recurrenceGroupId = recurrenceGroupId,
        )
        val savedId = repository.saveExpense(expense)
        _selectedExpenseId.value = savedId
    }

    fun deleteExpense(id: Long) {
        launchSaving {
            repository.deleteExpense(id)
            if (_selectedExpenseId.value == id) {
                _selectedExpenseId.value = null
            }
        }
    }

    fun saveCategory(name: String, colorHex: String, monthlyLimitCents: Long): Job =
        launchSaving { repository.saveCategory(name, colorHex, monthlyLimitCents) }

    fun updateCategory(id: Long, name: String, colorHex: String, monthlyLimitCents: Long): Job =
        launchSaving { repository.updateCategory(id, name, colorHex, monthlyLimitCents) }

    fun deleteCategory(id: Long) {
        launchSaving { repository.deleteCategory(id) }
    }
}
