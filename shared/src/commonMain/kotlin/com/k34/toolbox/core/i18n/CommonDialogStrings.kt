package com.k34.toolbox.core.i18n

import androidx.compose.runtime.Composable

/// Textos por defecto de los componentes genéricos de diálogo
/// (ConfirmDialog, SearchableSelectionDialog) — los usan como valor por
/// defecto de sus parámetros cuando el call site no pasa uno propio.
data class CommonDialogStrings(
    val confirm: String,
    val cancel: String,
    val select: String,
    val searchPlaceholder: String,
    val noResults: String,
)

private val commonDialogStringsEs = CommonDialogStrings(
    confirm = "Confirmar",
    cancel = "Cancelar",
    select = "Seleccionar",
    searchPlaceholder = "Buscar...",
    noResults = "Sin resultados",
)

private val commonDialogStringsEn = CommonDialogStrings(
    confirm = "Confirm",
    cancel = "Cancel",
    select = "Select",
    searchPlaceholder = "Search...",
    noResults = "No results",
)

@Composable
fun commonDialogStrings(): CommonDialogStrings =
    if (LocalAppLanguage.current == AppLanguage.EN) commonDialogStringsEn else commonDialogStringsEs
