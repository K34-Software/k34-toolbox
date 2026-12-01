package com.k34.toolbox.budgets.data

import com.k34.toolbox.budgets.domain.model.Article
import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.repository.BudgetsRepository
import com.k34.toolbox.core.db.Database
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import java.time.Instant as JavaInstant


class BudgetsRepositoryImpl(
    private val dao: BudgetsDao,
    private val database: Database,
) : BudgetsRepository {

    private val _clientsUpdates = MutableSharedFlow<List<com.k34.toolbox.budgets.domain.model.Client>>(replay = 0, extraBufferCapacity = 64)
    private val _articlesUpdates = MutableSharedFlow<List<Article>>(replay = 0, extraBufferCapacity = 64)
    private val _budgetsUpdates = MutableSharedFlow<List<Budget>>(replay = 0, extraBufferCapacity = 64)
    private val _templatesUpdates = MutableSharedFlow<List<Budget>>(replay = 0, extraBufferCapacity = 64)

    // Señal genérica para "algo cambió en las líneas de algún presupuesto".
    // observeLinesForBudget reconsulta filtrando por su propio budgetId en cada
    // señal, igual que NotesRepositoryImpl.observeNotesByEvent hace con
    // _eventLinksChanged.
    private val _linesChanged = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 64)

    override fun observeClients(): Flow<List<com.k34.toolbox.budgets.domain.model.Client>> =
        flow {
            val clients = database.k34Database.budgetsQueries
                .selectAllClients()
                .executeAsList()
            val mapped = clients.map(dao::mapDbClientToClient)
            emit(mapped)
            emitAll(_clientsUpdates)
        }.flowOn(Dispatchers.Default)

    override suspend fun saveClient(name: String, nif: String, address: String): Long =
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            // insert + lastInsertRowId deben ir en la misma transacción: el driver abre
            // una conexión JDBC nueva por cada consulta suelta, y lastInsertRowId() en
            // una conexión que nunca insertó nada devuelve 0 (ver Database.kt).
            val id = database.k34Database.budgetsQueries.transactionWithResult {
                database.k34Database.budgetsQueries.insertClient(name, nif, address, now)
                database.k34Database.budgetsQueries.lastInsertRowId().executeAsOne()
            }
            emitClientsUpdate()
            id
        }

    override suspend fun updateClient(id: Long, name: String, nif: String, address: String) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.updateClient(name, nif, address, id)
            emitClientsUpdate()
        }
    }

    override suspend fun deleteClient(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.deleteClient(id)
            emitClientsUpdate()
            emitBudgetsUpdate()
        }
    }

    private fun emitClientsUpdate() {
        val clients = database.k34Database.budgetsQueries.selectAllClients().executeAsList()
        _clientsUpdates.tryEmit(clients.map(dao::mapDbClientToClient))
    }

    override fun observeBudgets(): Flow<List<Budget>> =
        flow {
            val budgets = database.k34Database.budgetsQueries
                .selectAllBudgets()
                .executeAsList()
            val mapped = budgets.map(dao::mapDbBudgetToBudget)
            emit(mapped)
            emitAll(_budgetsUpdates)
        }.flowOn(Dispatchers.Default)

    override fun observeTemplates(): Flow<List<Budget>> =
        flow {
            val templates = database.k34Database.budgetsQueries
                .selectAllTemplates()
                .executeAsList()
            emit(templates.map(dao::mapDbBudgetToBudget))
            emitAll(_templatesUpdates)
        }.flowOn(Dispatchers.Default)

    override suspend fun getBudgetById(id: Long): Budget? =
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries
                .selectBudgetById(id)
                .executeAsOneOrNull()
                ?.let(dao::mapDbBudgetToBudget)
        }

    override suspend fun saveBudget(budget: Budget): Long =
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            val id = if (budget.id == 0L) {
                database.k34Database.budgetsQueries.transactionWithResult {
                    database.k34Database.budgetsQueries.insertBudget(
                        client_id = budget.clientId,
                        is_template = if (budget.isTemplate) 1L else 0L,
                        status = budget.status,
                        total_base_cents = budget.totalBaseCents,
                        total_vat_cents = budget.totalVatCents,
                        total_withholding_cents = budget.totalWithholdingCents,
                        total_amount_cents = budget.totalAmountCents,
                        created_at = budget.createdAt.toEpochMilliseconds(),
                        updated_at = now,
                        note = budget.note,
                    )
                    database.k34Database.budgetsQueries.lastInsertRowId().executeAsOne()
                }
            } else {
                database.k34Database.budgetsQueries.updateBudgetTotals(
                    total_base_cents = budget.totalBaseCents,
                    total_vat_cents = budget.totalVatCents,
                    total_withholding_cents = budget.totalWithholdingCents,
                    total_amount_cents = budget.totalAmountCents,
                    updated_at = now,
                    note = budget.note,
                    id = budget.id,
                )
                budget.id
            }
            emitBudgetsUpdate()
            id
        }

    override suspend fun updateBudgetStatus(id: Long, status: String) {
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            database.k34Database.budgetsQueries.updateBudgetStatus(status, now, id)
            emitBudgetsUpdate()
        }
    }

    override suspend fun deleteBudget(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.deleteBudget(id)
            emitBudgetsUpdate()
            _linesChanged.tryEmit(Unit)
        }
    }

    private fun emitBudgetsUpdate() {
        val budgets = database.k34Database.budgetsQueries.selectAllBudgets().executeAsList()
        _budgetsUpdates.tryEmit(budgets.map(dao::mapDbBudgetToBudget))
        val templates = database.k34Database.budgetsQueries.selectAllTemplates().executeAsList()
        _templatesUpdates.tryEmit(templates.map(dao::mapDbBudgetToBudget))
    }

    override fun observeLinesForBudget(budgetId: Long): Flow<List<BudgetLine>> =
        _linesChanged
            .onStart { emit(Unit) }
            .map {
                val lines = database.k34Database.budgetsQueries
                    .selectLinesForBudget(budgetId)
                    .executeAsList()
                    .map(dao::mapDbLineToLine)
                lines
            }
            .flowOn(Dispatchers.Default)

    override suspend fun saveBudgetLine(line: BudgetLine): Long =
        withContext(Dispatchers.IO) {
            val id = database.k34Database.budgetsQueries.transactionWithResult {
                database.k34Database.budgetsQueries.insertBudgetLine(
                    budget_id = line.budgetId,
                    concept = line.concept,
                    description = line.description,
                    quantity = line.quantity.toDouble(),
                    unit_price_cents = line.unitPriceCents,
                    vat_rate = line.vatPercentage.toDouble(),
                    withholding_rate = line.witholdingPercentage.toDouble(),
                    sort_order = 0,
                )
                database.k34Database.budgetsQueries.lastInsertRowId().executeAsOne()
            }
            _linesChanged.tryEmit(Unit)
            id
        }

    override suspend fun updateBudgetLine(line: BudgetLine) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.updateBudgetLine(
                concept = line.concept,
                description = line.description,
                quantity = line.quantity.toDouble(),
                unit_price_cents = line.unitPriceCents,
                vat_rate = line.vatPercentage.toDouble(),
                withholding_rate = line.witholdingPercentage.toDouble(),
                id = line.id,
            )
            _linesChanged.tryEmit(Unit)
        }
    }

    override suspend fun deleteBudgetLine(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.deleteBudgetLine(id)
            _linesChanged.tryEmit(Unit)
        }
    }

    override fun observeArticles(): Flow<List<Article>> =
        flow {
            val articles = database.k34Database.budgetsQueries
                .selectAllArticles()
                .executeAsList()
            val mapped = articles.map(dao::mapDbArticleToArticle)
            emit(mapped)
            emitAll(_articlesUpdates)
        }.flowOn(Dispatchers.Default)

    override suspend fun saveArticle(concept: String, description: String, unitPriceCents: Long, vatPercentage: Long): Long =
        withContext(Dispatchers.IO) {
            val now = JavaInstant.now().toEpochMilli()
            val id = database.k34Database.budgetsQueries.transactionWithResult {
                database.k34Database.budgetsQueries.insertArticle(
                    concept, description, unitPriceCents, vatPercentage.toDouble(), now
                )
                database.k34Database.budgetsQueries.lastInsertRowId().executeAsOne()
            }
            emitArticlesUpdate()
            id
        }

    override suspend fun updateArticle(id: Long, concept: String, description: String, unitPriceCents: Long, vatPercentage: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.updateArticle(
                concept, description, unitPriceCents, vatPercentage.toDouble(), id
            )
            emitArticlesUpdate()
        }
    }

    override suspend fun deleteArticle(id: Long) {
        withContext(Dispatchers.IO) {
            database.k34Database.budgetsQueries.deleteArticle(id)
            emitArticlesUpdate()
        }
    }

    private fun emitArticlesUpdate() {
        val articles = database.k34Database.budgetsQueries.selectAllArticles().executeAsList()
        _articlesUpdates.tryEmit(articles.map(dao::mapDbArticleToArticle))
    }
}
