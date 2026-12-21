package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.AccountKind
import kotlinx.serialization.Serializable

// Rutas de la pestaña Cuentas y de sus formularios a pantalla completa.
@Serializable
data object AccountsRoute

@Serializable
data class NewAccountRoute(val kindCode: String? = null) {
    constructor(kind: AccountKind) : this(kind.code)

    val kind: AccountKind? get() = kindCode?.let(AccountKind::fromCode)
}

@Serializable
data class EditAccountRoute(val accountId: String)
