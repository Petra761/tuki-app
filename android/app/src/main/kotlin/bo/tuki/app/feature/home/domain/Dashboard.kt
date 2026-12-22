package bo.tuki.app.feature.home.domain

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.roundToInt

interface HomeRepository {
    suspend fun load(month: YearMonth): Dashboard
}

data class Dashboard(
    val name: String?,
    val balance: Long,
    val income: Long,
    val expense: Long,
    val net: Long,
    val categories: List<CategoryTotal>,
    val recent: List<RecentMovement>,
) {
    val spentPercent: Int?
        get() = if (income > 0 && expense >= 0) {
            (100.0 * expense / income).roundToInt()
        } else {
            null
        }

    fun distribution(expenses: Boolean): List<Share> {
        val rows = categories.filter { it.expense == expenses }.sortedByDescending { it.cents }
        val base = rows.sumOf { it.cents.coerceAtLeast(0).toDouble() }
        return rows.map {
            val fraction = if (base > 0) it.cents.coerceAtLeast(0) / base else 0.0
            Share(it, fraction)
        }
    }
}

data class CategoryTotal(val name: String, val expense: Boolean, val cents: Long)

data class Share(val category: CategoryTotal, val fraction: Double) {
    val percent: Int get() = (fraction * 100).roundToInt()
}

data class RecentMovement(
    val id: String,
    val note: String?,
    val category: String,
    val icon: String,
    val date: LocalDate,
    val expense: Boolean,
    val cents: Long,
) {
    val credit: Boolean get() = if (expense) cents < 0 else cents > 0
    val smallDebit: Boolean get() = !credit && cents in -14999L..14999L
}

fun money(cents: Long, credit: Boolean? = null): String {
    val symbols = DecimalFormatSymbols(Locale.ROOT).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val value = DecimalFormat("#,##0.00", symbols).format(BigDecimal.valueOf(cents, 2).abs())
    val sign = when {
        credit == true -> "+"
        credit == false || cents < 0 -> "−"
        else -> ""
    }
    return "${sign}Bs $value"
}
