package com.k34.toolbox.core.util

import com.k34.toolbox.core.i18n.AppLanguage
import java.time.DayOfWeek
import java.time.Month

/// Largo ("Septiembre", "Lunes") o corto ("Sep", "Lun"). Siempre con la inicial
/// en mayúscula y sin punto, porque se usan como títulos y cabeceras.
enum class DateNameStyle { FULL, SHORT }

/// Único punto de verdad para los nombres de meses y días de la semana en toda
/// la app. Tablas propias para es/en en vez de los datos de idioma del JDK: el
/// runtime recortado del instalador (jlink) no incluye jdk.localedata, y sin él
/// Month.getDisplayName(..., es) devuelve "Jan".."Dec" en inglés. Además, CLDR
/// cambia entre versiones del JDK ("sept" en español, "Sept" en en-GB).
fun monthName(month: Month, language: AppLanguage, style: DateNameStyle = DateNameStyle.FULL): String =
    when (language) {
        AppLanguage.ES -> if (style == DateNameStyle.FULL) MONTHS_ES_FULL else MONTHS_ES_SHORT
        AppLanguage.EN -> if (style == DateNameStyle.FULL) MONTHS_EN_FULL else MONTHS_EN_SHORT
    }[month.value - 1]

fun monthName(month: kotlinx.datetime.Month, language: AppLanguage, style: DateNameStyle = DateNameStyle.FULL): String =
    monthName(Month.of(month.ordinal + 1), language, style)

fun dayOfWeekName(day: DayOfWeek, language: AppLanguage, style: DateNameStyle = DateNameStyle.FULL): String =
    when (language) {
        AppLanguage.ES -> if (style == DateNameStyle.FULL) DAYS_ES_FULL else DAYS_ES_SHORT
        AppLanguage.EN -> if (style == DateNameStyle.FULL) DAYS_EN_FULL else DAYS_EN_SHORT
    }[day.value - 1]

private val MONTHS_ES_FULL = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
)
private val MONTHS_ES_SHORT = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
private val MONTHS_EN_FULL = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
private val MONTHS_EN_SHORT = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

// Orden ISO: lunes = 1 ... domingo = 7 (DayOfWeek.value).
private val DAYS_ES_FULL = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
private val DAYS_ES_SHORT = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
private val DAYS_EN_FULL = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
private val DAYS_EN_SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
