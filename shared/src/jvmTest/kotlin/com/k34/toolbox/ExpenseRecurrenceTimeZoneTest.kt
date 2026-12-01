package com.k34.toolbox

import com.k34.toolbox.expenses.data.ExpensesDao
import com.k34.toolbox.expenses.data.ExpensesRepositoryImpl
import com.k34.toolbox.expenses.domain.model.Expense
import kotlinx.coroutines.runBlocking
import java.util.TimeZone
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

/// Las instancias de gastos recurrentes se generan a medianoche UTC, como las que
/// crea el formulario, sea cual sea la zona horaria del equipo. Antes, en
/// Europe/Madrid caían a las 23:00Z del día anterior (y se veían en el mes anterior).
class ExpenseRecurrenceTimeZoneTest {
    private val folder = TestDataFolder()
    private val originalZone: TimeZone = TimeZone.getDefault()

    @AfterTest
    fun tearDown() {
        TimeZone.setDefault(originalZone)
        folder.cleanup()
    }

    private fun utc(iso: String) = Instant.parse(iso)

    private fun generatedDates(zone: String): List<Instant> = runBlocking {
        TimeZone.setDefault(TimeZone.getTimeZone(zone))
        val repository = ExpensesRepositoryImpl(ExpensesDao(), folder.database)
        val categoryId = repository.saveCategory("Alquiler", "#00BCD4", 0)
        repository.saveExpense(
            Expense(
                categoryId = categoryId,
                type = "expense",
                amountCents = 80_000,
                date = utc("2026-01-01T00:00:00Z"),
                frequency = "monthly",
            ),
        )

        repository.generateDueRecurrences(now = utc("2026-03-15T12:00:00Z"))

        folder.database.k34Database.expensesQueries.selectExpensesBetween(0, Long.MAX_VALUE).executeAsList()
            .map { Instant.fromEpochMilliseconds(it.date) }
            .sorted()
    }

    @Test
    fun `monthly instances land on utc midnight of the same day in madrid`() {
        assertEquals(
            listOf(utc("2026-01-01T00:00:00Z"), utc("2026-02-01T00:00:00Z"), utc("2026-03-01T00:00:00Z")),
            generatedDates("Europe/Madrid"),
        )
    }

    @Test
    fun `monthly instances land on utc midnight west of utc too`() {
        assertEquals(
            listOf(utc("2026-01-01T00:00:00Z"), utc("2026-02-01T00:00:00Z"), utc("2026-03-01T00:00:00Z")),
            generatedDates("America/Mexico_City"),
        )
    }
}
