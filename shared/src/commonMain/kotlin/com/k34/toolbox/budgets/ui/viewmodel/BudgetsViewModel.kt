package com.k34.toolbox.budgets.ui.viewmodel

import com.k34.toolbox.budgets.domain.usecase.BudgetTotals
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k34.toolbox.budgets.domain.model.Article
import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.model.Client
import com.k34.toolbox.budgets.domain.repository.BudgetsRepository
import com.k34.toolbox.budgets.domain.usecase.RecalculateBudgetTotals
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import kotlin.time.Instant
import java.time.Instant as JavaInstant


class BudgetsViewModel(
    val repository: BudgetsRepository,
    private val recalculate: RecalculateBudgetTotals,
) : ViewModel() {
    val clients: StateFlow<List<Client>> = repository.observeClients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val articles: StateFlow<List<Article>> = repository.observeArticles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<Budget>> = repository.observeBudgets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<Budget>> = repository.observeTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedBudgetId = MutableStateFlow<Long?>(null)
    val selectedBudgetId: StateFlow<Long?> = _selectedBudgetId.asStateFlow()

    private val _lines = MutableStateFlow<List<BudgetLine>>(emptyList())
    val lines: StateFlow<List<BudgetLine>> = _lines.asStateFlow()

    // Job del collector de observeLinesForBudget en curso. Sin cancelarlo, cada
    // llamada a selectBudget() apilaba un colector nuevo sin matar el anterior:
    // como observeLinesForBudget es reactivo (señal compartida _linesChanged),
    // cualquier escritura futura reactivaba TODOS los colectores viejos a la vez,
    // y el último en escribir _lines.value ganaba con datos de un presupuesto que
    // ya no era el seleccionado.
    private var linesJob: Job? = null

    // Ids locales únicos (negativos) para líneas todavía no guardadas en BD: todas
    // llegaban con id=0L desde el formulario, así que removeLine(id) borraba TODAS
    // las líneas nuevas a la vez en vez de solo una (colisionaban en el mismo id).
    // Los ids reales de BD son siempre positivos (AUTOINCREMENT), así que un
    // contador negativo nunca choca con uno real.
    private var nextLocalLineId = -1L

    private val _totals = MutableStateFlow(BudgetTotals.ZERO)
    val totals: StateFlow<BudgetTotals> = _totals.asStateFlow()

    // Señal para un indicador de "Guardando…" en la UI (mismo patrón que
    // Calendar/NotesViewModel): true mientras haya al menos una escritura en vuelo.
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

    fun selectBudget(budgetId: Long) {
        _selectedBudgetId.value = budgetId
        linesJob?.cancel()
        linesJob = viewModelScope.launch {
            repository.observeLinesForBudget(budgetId).collect { lines ->
                _lines.value = lines
                recalculateTotals()
            }
        }
    }

    // Limpia la selección y arranca un presupuesto nuevo desde cero (sin cliente ni
    // líneas todavía; nada de esto toca la BD hasta createBudget()).
    fun startNewBudget() {
        linesJob?.cancel()
        _selectedBudgetId.value = null
        _lines.value = emptyList()
        recalculateTotals()
    }

    fun clearSelection() {
        linesJob?.cancel()
        _selectedBudgetId.value = null
        _lines.value = emptyList()
        recalculateTotals()
    }

    // Si el presupuesto ya existe en BD (se está editando uno ya creado), las
    // líneas se guardan/actualizan/borran al instante — no hace falta pasar por
    // "Guardar cambios" para que una línea quede persistida. Solo en el flujo de
    // "Nuevo presupuesto" (sin budgetId todavía) las líneas siguen viviendo en
    // memoria hasta createBudget().
    fun addLine(line: BudgetLine) {
        val budgetId = _selectedBudgetId.value
        if (budgetId != null) {
            launchSaving {
                repository.saveBudgetLine(line.copy(budgetId = budgetId))
                persistTotalsForBudget(budgetId)
            }
        } else {
            val newLine = line.copy(id = nextLocalLineId--, budgetId = 0L)
            _lines.value = _lines.value + newLine
            recalculateTotals()
        }
    }

    fun updateLine(line: BudgetLine) {
        val budgetId = _selectedBudgetId.value
        if (budgetId != null && line.id > 0) {
            launchSaving {
                repository.updateBudgetLine(line)
                persistTotalsForBudget(budgetId)
            }
        } else {
            _lines.value = _lines.value.map { if (it.id == line.id) line else it }
            recalculateTotals()
        }
    }

    fun removeLine(lineId: Long) {
        val budgetId = _selectedBudgetId.value
        if (budgetId != null && lineId > 0) {
            launchSaving {
                repository.deleteBudgetLine(lineId)
                persistTotalsForBudget(budgetId)
            }
        } else {
            _lines.value = _lines.value.filter { it.id != lineId }
            recalculateTotals()
        }
    }

    // Recalcula los totales a partir del estado real en BD (tras un insert/
    // update/delete de línea) y los persiste en el presupuesto — así la lista
    // de presupuestos (que muestra budget.totalAmountCents) nunca queda
    // desactualizada esperando a que se pulse "Guardar cambios".
    private suspend fun persistTotalsForBudget(budgetId: Long) {
        val freshLines = repository.observeLinesForBudget(budgetId).first()
        val (base, vat, withholding) = recalculate(freshLines)
        val existing = repository.getBudgetById(budgetId) ?: return
        repository.saveBudget(
            existing.copy(
                totalBaseCents = base,
                totalVatCents = vat,
                totalWithholdingCents = withholding,
                totalAmountCents = base + vat - withholding,
            )
        )
    }

    fun recalculateTotals() {
        _totals.value = recalculate(_lines.value)
    }

    // Crea el presupuesto + sus líneas, y deja el nuevo presupuesto seleccionado
    // (pasa a modo "ver") en vez de dejar la pantalla en un estado ambiguo.
    fun createBudget(clientId: Long, isTemplate: Boolean = false, note: String = ""): Job {
        return launchSaving {
            val now = Instant.fromEpochMilliseconds(JavaInstant.now().toEpochMilli())
            val (base, vat, withholding) = recalculate(_lines.value)
            val budget = Budget(
                clientId = clientId,
                isTemplate = isTemplate,
                totalBaseCents = base,
                totalVatCents = vat,
                totalWithholdingCents = withholding,
                totalAmountCents = base + vat - withholding,
                createdAt = now,
                updatedAt = now,
                note = note,
            )
            val budgetId = repository.saveBudget(budget)
            _lines.value.forEach { line ->
                repository.saveBudgetLine(line.copy(budgetId = budgetId))
            }
            selectBudget(budgetId)
        }
    }

    // Guarda los cambios de un presupuesto YA existente. Las líneas ya no pasan
    // por aquí — addLine/updateLine/removeLine las persisten al instante en
    // cuanto hay un budgetId — así que esto solo actualiza la nota.
    fun saveEditedBudget(note: String): Job {
        val budgetId = _selectedBudgetId.value ?: return launchSaving {}
        return launchSaving {
            val existing = repository.getBudgetById(budgetId) ?: return@launchSaving
            repository.saveBudget(existing.copy(note = note))
        }
    }

    fun updateStatus(budgetId: Long, status: String) {
        launchSaving {
            repository.updateBudgetStatus(budgetId, status)
        }
    }

    fun deleteBudget(budgetId: Long) {
        launchSaving {
            repository.deleteBudget(budgetId)
            if (_selectedBudgetId.value == budgetId) {
                _selectedBudgetId.value = null
                _lines.value = emptyList()
            }
        }
    }

    fun updateClient(id: Long, name: String, nif: String, address: String): Job =
        launchSaving { repository.updateClient(id, name, nif, address) }

    fun deleteClient(id: Long) {
        launchSaving { repository.deleteClient(id) }
    }

    fun updateArticle(id: Long, concept: String, description: String, unitPriceCents: Long, vatPercentage: Long): Job =
        launchSaving { repository.updateArticle(id, concept, description, unitPriceCents, vatPercentage) }

    fun deleteArticle(id: Long) {
        launchSaving { repository.deleteArticle(id) }
    }
}
