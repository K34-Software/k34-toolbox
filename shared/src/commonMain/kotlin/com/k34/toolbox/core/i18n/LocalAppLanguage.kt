package com.k34.toolbox.core.i18n

import androidx.compose.runtime.compositionLocalOf

/// Idioma activo de la app (AppSettings.language, "es"/"en"), proveído una vez
/// en la raíz (App.kt) y leído desde cualquier composable anidado sin tener
/// que pasarlo por parámetro. Cada módulo expone su propio "<modulo>Strings()"
/// @Composable que lee este CompositionLocal y devuelve el data class de
/// textos correspondiente (ver budgets/i18n/BudgetsStrings.kt, etc.).
val LocalAppLanguage = compositionLocalOf { AppLanguage.ES }
