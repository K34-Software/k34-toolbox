package com.k34.toolbox.core.util

/// Formatea céntimos como texto legible ("1234,56 €"). Único punto de verdad:
/// antes era una copia privada en BudgetsScreen.kt; ahora también la usa Gastos.
fun Long.formatAsCurrency(): String {
    val sign = if (this < 0) "-" else ""
    val abs = kotlin.math.abs(this)
    val euros = abs / 100
    val centsPart = (abs % 100).toString().padStart(2, '0')
    return "$sign$euros,$centsPart €"
}

/// Parsea un importe escrito por el usuario a céntimos, o null si no es válido.
/// Trabaja solo con texto y enteros (sin Double, que no representa 0,10 exacto).
/// Acepta "12", "12,5", "12.50", "-3,2", "1.234,56", "1,234.56", "1.234.567" y
/// "1 234,56", con o sin "€". Reglas para separar miles de decimales:
///  - Si hay "." y ",", el que aparece último es el decimal; el otro, de miles.
///  - Si solo hay uno y aparece varias veces, es de miles ("1.234.567").
///  - Si aparece una vez seguido de exactamente 3 cifras, es de miles ("1.234"
///    = 1234 €); con 1 o 2 cifras es decimal ("12,5" = 12,50 €).
///  - Más de 2 decimales, grupos de miles mal formados o texto extra -> null.
fun parseAmountToCents(input: String): Long? {
    var text = input.replace("€", "").replace("\u00A0", "").replace(" ", "").trim()
    if (text.isEmpty()) return null
    val negative = text.startsWith("-")
    if (negative || text.startsWith("+")) text = text.substring(1)
    if (text.isEmpty() || text.any { it !in '0'..'9' && it != '.' && it != ',' }) return null

    val lastDot = text.lastIndexOf('.')
    val lastComma = text.lastIndexOf(',')
    val decimalSeparator: Char? = when {
        lastDot >= 0 && lastComma >= 0 -> if (lastDot > lastComma) '.' else ','
        lastDot < 0 && lastComma < 0 -> null
        else -> {
            val sep = if (lastDot >= 0) '.' else ','
            val count = text.count { it == sep }
            val digitsAfter = text.length - text.lastIndexOf(sep) - 1
            if (count > 1 || digitsAfter == 3) null else sep
        }
    }

    val integerPart: String
    val fractionPart: String
    if (decimalSeparator != null) {
        val idx = text.lastIndexOf(decimalSeparator)
        integerPart = text.substring(0, idx)
        fractionPart = text.substring(idx + 1)
        if (fractionPart.isEmpty() || fractionPart.length > 2 || fractionPart.any { !it.isDigit() }) return null
    } else {
        integerPart = text
        fractionPart = ""
    }

    // Separadores de miles: grupos de 3 cifras tras el primero (1-3 cifras).
    val groups = integerPart.split('.', ',')
    if (groups.size > 1) {
        if (groups.first().isEmpty() || groups.first().length > 3 || groups.drop(1).any { it.length != 3 }) return null
    }
    val digits = groups.joinToString("")
    if (digits.isEmpty() && fractionPart.isEmpty()) return null
    if (digits.length > 15) return null

    val euros = if (digits.isEmpty()) 0L else digits.toLong()
    val cents = fractionPart.padEnd(2, '0').ifEmpty { "00" }.toLong()
    val total = euros * 100 + cents
    return if (negative) -total else total
}
