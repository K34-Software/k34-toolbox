package com.k34.toolbox.budgets.domain.repository

import com.k34.toolbox.budgets.domain.model.Article
import com.k34.toolbox.budgets.domain.model.Budget
import com.k34.toolbox.budgets.domain.model.BudgetLine
import com.k34.toolbox.budgets.domain.model.Client
import kotlinx.coroutines.flow.Flow

interface BudgetsRepository {
    fun observeClients(): Flow<List<Client>>
    suspend fun saveClient(name: String, nif: String, address: String): Long
    suspend fun updateClient(id: Long, name: String, nif: String, address: String)
    suspend fun deleteClient(id: Long)

    fun observeBudgets(): Flow<List<Budget>>
    fun observeTemplates(): Flow<List<Budget>>
    suspend fun getBudgetById(id: Long): Budget?
    suspend fun saveBudget(budget: Budget): Long
    suspend fun updateBudgetStatus(id: Long, status: String)
    suspend fun deleteBudget(id: Long)

    fun observeLinesForBudget(budgetId: Long): Flow<List<BudgetLine>>
    suspend fun saveBudgetLine(line: BudgetLine): Long
    suspend fun updateBudgetLine(line: BudgetLine)
    suspend fun deleteBudgetLine(id: Long)

    fun observeArticles(): Flow<List<Article>>
    suspend fun saveArticle(concept: String, description: String, unitPriceCents: Long, vatPercentage: Long): Long
    suspend fun updateArticle(id: Long, concept: String, description: String, unitPriceCents: Long, vatPercentage: Long)
    suspend fun deleteArticle(id: Long)
}
