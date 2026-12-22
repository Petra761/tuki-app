package bo.tuki.app.feature.accounts.ui

import bo.tuki.app.feature.accounts.domain.MoneyCents

// Limpieza del campo de monto. El texto visible siempre usa coma decimal; el punto
// tecleado vale como coma y al pegar se reconocen los separadores de miles.
// El valor de negocio se convierte con MoneyCents a centavos enteros (Long).
internal object AccountAmountInput {
    private const val MAX_INTEGER_DIGITS = 9

    fun sanitize(raw: String, pasted: Boolean = false): String {
        val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }
        val separator = maxOf(filtered.lastIndexOf('.'), filtered.lastIndexOf(','))
        if (separator < 0) return filtered.take(MAX_INTEGER_DIGITS)

        val before = filtered.take(separator).filter { it.isDigit() }
        val after = filtered.drop(separator + 1).filter { it.isDigit() }
        val isThousandsPaste = pasted && after.length > 2
        return when {
            isThousandsPaste -> (before + after).take(MAX_INTEGER_DIGITS)
            else -> "${before.take(MAX_INTEGER_DIGITS)},${after.take(2)}"
        }
    }

    fun exceedsMax(raw: String): Boolean {
        val filtered = raw.filter { it.isDigit() || it == '.' || it == ',' }
        val separator = maxOf(filtered.lastIndexOf('.'), filtered.lastIndexOf(','))
        val integer = if (separator < 0) filtered else filtered.take(separator)
        return integer.count { it.isDigit() } > MAX_INTEGER_DIGITS
    }

    fun toCents(text: String): Long = MoneyCents.parseToCents(text) ?: 0L

    fun hasMinus(raw: String): Boolean = raw.trim().startsWith("-") || raw.trim().startsWith("−")
}
