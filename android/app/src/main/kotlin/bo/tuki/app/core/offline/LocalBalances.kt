package bo.tuki.app.core.offline

// Efecto del movimiento en el saldo: un ingreso suma y un gasto resta. Un monto negativo
// (reembolso o devolución) invierte ese efecto.
val MovementEntity.signedCents: Long
    get() = if (type == "income") amountCents else -amountCents

// Saldo de cada cuenta por su id: el inicial más sus movimientos guardados en el celular,
// incluidos los que todavía no se sincronizan.
fun balancesByAccount(
    accounts: List<AccountEntity>,
    movements: List<MovementEntity>,
): Map<String, Long> {
    val netByAccount = movements.groupBy { it.accountId }
        .mapValues { (_, rows) -> rows.sumOf { it.signedCents } }
    return accounts.associate { it.id to it.initialBalanceCents + (netByAccount[it.id] ?: 0L) }
}
