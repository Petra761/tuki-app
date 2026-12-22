package bo.tuki.app.feature.accounts.domain

// Códigos estables del contrato: cash, card, digital_wallet y person.
enum class AccountKind(val code: String) {
    CASH("cash"),
    CARD("card"),
    DIGITAL_WALLET("digital_wallet"),
    PERSON("person"),
    ;

    companion object {
        fun fromCode(code: String): AccountKind? = entries.firstOrNull { it.code == code }
    }
}
