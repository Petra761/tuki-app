package bo.tuki.app.feature.accounts.data

import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountKind
import kotlinx.serialization.Serializable

// Esquemas de openapi.yaml. El tipo se serializa como código estable (cash, card,
// digital_wallet o person) y el dinero como entero en centavos.
@Serializable
data class AccountDto(
    val id: String,
    val name: String,
    val kind: String,
    val initialBalanceCents: Long,
    val balanceCents: Long,
    val includeInTotal: Boolean,
    val archived: Boolean,
    val createdAt: String,
) {
    fun toDomain(): Account = Account(
        id = id,
        name = name,
        kind = AccountKind.fromCode(kind) ?: error("Tipo de cuenta desconocido: $kind"),
        initialBalanceCents = initialBalanceCents,
        balanceCents = balanceCents,
        includeInTotal = includeInTotal,
        archived = archived,
        createdAt = createdAt,
    )
}

@Serializable
data class AccountListDto(val items: List<AccountDto>)

@Serializable
data class CreateAccountRequestDto(
    val name: String,
    val kind: String,
    val initialBalanceCents: Long,
    val includeInTotal: Boolean,
)

@Serializable
data class UpdateAccountRequestDto(
    val name: String,
    val kind: String,
    val includeInTotal: Boolean,
)

@Serializable
data class TotalBalanceDto(val totalBalanceCents: Long)
