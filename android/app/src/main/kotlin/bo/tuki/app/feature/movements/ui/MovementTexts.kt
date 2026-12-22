package bo.tuki.app.feature.movements.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import bo.tuki.app.R
import bo.tuki.app.feature.accounts.domain.MoneyCents
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish: Locale = Locale.forLanguageTag("es")
private val shortDay = DateTimeFormatter.ofPattern("EEE d MMM", spanish)
private val shortDayWithYear = DateTimeFormatter.ofPattern("EEE d MMM yyyy", spanish)
private val monthAndYear = DateTimeFormatter.ofPattern("LLLL yyyy", spanish)
private val fullMonth = DateTimeFormatter.ofPattern("LLLL", spanish)
private val shortMonth = DateTimeFormatter.ofPattern("LLL", spanish)

// "Hoy", "Ayer" o "mié 9 dic"; con el año si no es el actual.
@Composable
internal fun dayLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.movement_today)
    today.minusDays(1) -> stringResource(R.string.movement_yesterday)
    else -> shortDate(date, today)
}

internal fun shortDate(date: LocalDate, today: LocalDate): String {
    val format = if (date.year == today.year) shortDay else shortDayWithYear
    // Según la versión de Android, las abreviaturas llegan con punto o sin él.
    return date.format(format).replace(".", "")
}

internal fun monthLabel(month: YearMonth): String =
    month.format(monthAndYear).replaceFirstChar { it.titlecase(spanish) }

// "Dic 2026", para pantallas angostas.
internal fun compactMonthLabel(month: YearMonth): String =
    "${shortMonthLabel(month).replaceFirstChar { it.titlecase(spanish) }} ${month.year}"

internal fun monthName(month: YearMonth): String =
    month.format(fullMonth).replaceFirstChar { it.titlecase(spanish) }

internal fun shortMonthLabel(month: YearMonth): String = month.format(shortMonth).replace(".", "")

@Composable
internal fun moneyText(cents: Long, withPlus: Boolean = false): String =
    MoneyCents.format(cents, stringResource(R.string.currency_symbol), showPositiveSign = withPlus)
