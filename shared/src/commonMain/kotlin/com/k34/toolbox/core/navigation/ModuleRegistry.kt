package com.k34.toolbox.core.navigation

import com.k34.toolbox.core.settings.AppSettings
import org.jetbrains.compose.resources.DrawableResource
import toolbox.shared.generated.resources.Res
import toolbox.shared.generated.resources.ic_budgets
import toolbox.shared.generated.resources.ic_calendar
import toolbox.shared.generated.resources.ic_expenses
import toolbox.shared.generated.resources.ic_notes
import toolbox.shared.generated.resources.ic_settings

/// El nombre visible de cada módulo está en CommonStrings.moduleName (ES/EN).
enum class K34Module(
    val svgResource: DrawableResource
) {
    CALENDAR(Res.drawable.ic_calendar),
    NOTES(Res.drawable.ic_notes),
    BUDGETS(Res.drawable.ic_budgets),
    EXPENSES(Res.drawable.ic_expenses),
    SETTINGS(Res.drawable.ic_settings)
}

object ModuleRegistry {
    fun getActiveModules(settings: AppSettings): List<K34Module> {
        val modules = mutableListOf<K34Module>()
        if (settings.calendarEnabled) modules.add(K34Module.CALENDAR)
        if (settings.notesEnabled) modules.add(K34Module.NOTES)
        if (settings.budgetsEnabled) modules.add(K34Module.BUDGETS)
        if (settings.expensesEnabled) modules.add(K34Module.EXPENSES)
        modules.add((K34Module.SETTINGS))
        return modules
    }
}
