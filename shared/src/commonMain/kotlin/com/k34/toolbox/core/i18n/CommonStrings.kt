package com.k34.toolbox.core.i18n

import androidx.compose.runtime.Composable
import com.k34.toolbox.core.navigation.K34Module
import com.k34.toolbox.core.util.monthName as localizedMonthName
import kotlinx.datetime.Month

/// Textos compartidos por varias pantallas: nombres de módulo, botones de
/// icono genéricos (para lectores de pantalla) y estados comunes.
data class CommonStrings(
    val moduleName: (K34Module) -> String,
    val close: String,
    val add: String,
    val seeAll: String,
    val saving: String,
    val noItemsAvailable: String,
    val language: AppLanguage,
) {
    /// "Septiembre" / "September": nombre del mes en el idioma de la app (ver core/util/DateNames.kt).
    fun monthName(month: Month): String = localizedMonthName(month, language)

    fun monthName(month: java.time.Month): String = localizedMonthName(month, language)
}

private val commonStringsEs = CommonStrings(
    moduleName = { module ->
        when (module) {
            K34Module.CALENDAR -> "Calendario"
            K34Module.NOTES -> "Notas"
            K34Module.BUDGETS -> "Presupuestos"
            K34Module.EXPENSES -> "Gastos"
            K34Module.SETTINGS -> "Configuración"
        }
    },
    close = "Cerrar",
    add = "Añadir",
    seeAll = "Ver todo",
    saving = "Guardando…",
    noItemsAvailable = "No hay elementos disponibles",
    language = AppLanguage.ES,
)

private val commonStringsEn = CommonStrings(
    moduleName = { module ->
        when (module) {
            K34Module.CALENDAR -> "Calendar"
            K34Module.NOTES -> "Notes"
            K34Module.BUDGETS -> "Budgets"
            K34Module.EXPENSES -> "Expenses"
            K34Module.SETTINGS -> "Settings"
        }
    },
    close = "Close",
    add = "Add",
    seeAll = "See all",
    saving = "Saving…",
    noItemsAvailable = "No items available",
    language = AppLanguage.EN,
)

fun commonStrings(language: AppLanguage): CommonStrings =
    if (language == AppLanguage.EN) commonStringsEn else commonStringsEs

@Composable
fun commonStrings(): CommonStrings = commonStrings(LocalAppLanguage.current)
