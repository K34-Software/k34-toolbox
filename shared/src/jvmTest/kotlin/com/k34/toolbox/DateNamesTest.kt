package com.k34.toolbox

import com.k34.toolbox.core.i18n.AppLanguage
import com.k34.toolbox.core.util.DateNameStyle
import com.k34.toolbox.core.util.dayOfWeekName
import com.k34.toolbox.core.util.monthName
import java.time.DayOfWeek
import java.time.Month
import kotlin.test.Test
import kotlin.test.assertEquals

/// Salida exacta de los nombres de meses y días. No dependen de los datos de
/// idioma del JDK (el runtime del instalador no los incluye).
class DateNamesTest {
    private fun months(lang: AppLanguage, style: DateNameStyle) = Month.entries.map { monthName(it, lang, style) }
    private fun days(lang: AppLanguage, style: DateNameStyle) = DayOfWeek.entries.map { dayOfWeekName(it, lang, style) }

    @Test
    fun `spanish month names`() {
        assertEquals(
            listOf("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"),
            months(AppLanguage.ES, DateNameStyle.FULL),
        )
        assertEquals(
            listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"),
            months(AppLanguage.ES, DateNameStyle.SHORT),
        )
    }

    @Test
    fun `english month names`() {
        assertEquals(
            listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
            months(AppLanguage.EN, DateNameStyle.FULL),
        )
        assertEquals(
            listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
            months(AppLanguage.EN, DateNameStyle.SHORT),
        )
    }

    @Test
    fun `spanish day names`() {
        assertEquals(listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"), days(AppLanguage.ES, DateNameStyle.FULL))
        assertEquals(listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"), days(AppLanguage.ES, DateNameStyle.SHORT))
    }

    @Test
    fun `english day names`() {
        assertEquals(listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"), days(AppLanguage.EN, DateNameStyle.FULL))
        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), days(AppLanguage.EN, DateNameStyle.SHORT))
    }

    @Test
    fun `kotlinx month maps to the same name`() {
        assertEquals("Septiembre", monthName(kotlinx.datetime.Month.SEPTEMBER, AppLanguage.ES))
        assertEquals("December", monthName(kotlinx.datetime.Month.DECEMBER, AppLanguage.EN))
    }
}
