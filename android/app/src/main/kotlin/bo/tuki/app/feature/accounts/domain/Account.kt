package bo.tuki.app.feature.accounts.domain

// Cuenta tal como la expone el backend. El dinero viaja siempre en centavos.
// createdAt se conserva como texto ISO para mantener este paquete libre de Android.
data class Account(
    val id: String,
    val name: String,
    val kind: AccountKind,
    val initialBalanceCents: Long,
    val balanceCents: Long,
    val includeInTotal: Boolean,
    val archived: Boolean,
    val createdAt: String,
)
