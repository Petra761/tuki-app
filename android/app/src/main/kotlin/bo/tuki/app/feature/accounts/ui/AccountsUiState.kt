package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError

// Estado de la pestaña Cuentas. Las secciones se pliegan en la UI y su apertura viaja
// aquí para poder probarla sin Compose.
data class AccountsUiState(
    val isLoading: Boolean = false,
    val accounts: List<Account> = emptyList(),
    val totalBalanceCents: Long = 0L,
    val error: AccountsError? = null,
    val expandedKinds: Set<AccountKind> = AccountKind.entries.toSet(),
) {
    fun isExpanded(kind: AccountKind): Boolean = kind in expandedKinds

    fun accountsOf(kind: AccountKind): List<Account> = accounts.filter { it.kind == kind }

    fun sumOf(kind: AccountKind): Long = accountsOf(kind).sumOf { it.balanceCents }
}
