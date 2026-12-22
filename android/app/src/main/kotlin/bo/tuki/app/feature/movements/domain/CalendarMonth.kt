package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import java.time.YearMonth

private const val DAYS_IN_WEEK = 7

// Semanas de un mes para la vista de calendario, desde el lunes. Los huecos de otros meses
// van nulos.
fun calendarWeeks(month: YearMonth): List<List<LocalDate?>> {
    val blanks = List<LocalDate?>(month.atDay(1).dayOfWeek.value - 1) { null }
    val days = (1..month.lengthOfMonth()).map { month.atDay(it) }
    return (blanks + days).chunked(DAYS_IN_WEEK).map { week ->
        week + List(DAYS_IN_WEEK - week.size) { null }
    }
}
