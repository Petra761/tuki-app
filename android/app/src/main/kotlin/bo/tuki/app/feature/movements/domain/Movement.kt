package bo.tuki.app.feature.movements.domain

import java.time.LocalDate
import java.time.ZoneId

// Movimiento ya guardado. El monto va en centavos y con signo: uno negativo es un
// reembolso (gasto) o una devolución (ingreso). Nunca es 0.
data class Movement(
    val id: String,
    val type: MovementType,
    val amountCents: Long,
    val date: LocalDate,
    val note: String?,
    val accountId: String,
    val accountName: String,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
) {
    // Efecto en el saldo: positivo si entra dinero y negativo si sale.
    val balanceEffectCents: Long get() = balanceEffect(type, amountCents)
}

// Lo que la persona elige en el formulario.
data class MovementInput(
    val type: MovementType,
    val amountCents: Long,
    val date: LocalDate,
    val note: String?,
    val accountId: String,
    val categoryId: String,
)

fun balanceEffect(type: MovementType, amountCents: Long): Long =
    if (type == MovementType.INCOME) amountCents else -amountCents

// El día se cuenta en Bolivia, como en el backend, aunque el celular tenga otra zona.
val BOLIVIA_ZONE: ZoneId = ZoneId.of("America/La_Paz")

fun todayInBolivia(): LocalDate = LocalDate.now(BOLIVIA_ZONE)
