package bo.tuki.app.feature.home.domain

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface HomeRepository {
    suspend fun load(month: YearMonth): Dashboard

    // El resumen al día: vuelve a emitir cuando cambian los datos.
    fun observe(month: YearMonth): Flow<Dashboard> = flow { emit(load(month)) }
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

data class CategoryTotal(val name: String, val expense: Boolean, val cents: Long) {
    val balanceEffectCents: Long get() = if (expense) -cents else cents
}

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
    // Lo que suma (+) o resta (−) al saldo. Un monto negativo es un reembolso o devolución.
    val balanceEffectCents: Long get() = if (expense) -cents else cents
}
