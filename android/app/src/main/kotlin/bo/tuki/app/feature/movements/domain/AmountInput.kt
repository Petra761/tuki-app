package bo.tuki.app.feature.movements.domain

// Lo tecleado en el teclado de monto, por ejemplo "1234,5". Se guarda como texto para
// mostrarlo tal cual y se convierte a centavos enteros, sin pasar por decimales.
data class AmountInput(val text: String = "") {
    val cents: Long
        get() {
            val whole = text.substringBefore(',').ifEmpty { "0" }.toLong()
            val fraction = text.substringAfter(',', "").padEnd(2, '0').toLong()
            return whole * 100 + fraction
        }

    // Con separador de miles: "1.234,5".
    val formatted: String
        get() {
            val whole = text.substringBefore(',').ifEmpty { "0" }
            val grouped = whole.reversed().chunked(3).joinToString(".").reversed()
            return if (',' in text) "$grouped,${text.substringAfter(',')}" else grouped
        }

    fun digit(digit: Int): AmountInput {
        val whole = text.substringBefore(',')
        return when {
            ',' in text -> if (text.substringAfter(',').length < 2) add(digit) else this
            whole == "0" -> AmountInput(digit.toString())
            whole.length < MAX_WHOLE_DIGITS -> add(digit)
            else -> this
        }
    }

    fun comma(): AmountInput = if (',' in text) this else AmountInput(text.ifEmpty { "0" } + ",")

    fun delete(): AmountInput = AmountInput(text.dropLast(1))

    private fun add(digit: Int) = AmountInput(text + digit)

    private companion object {
        // Hasta 99.999.999,99, el tope del contrato.
        const val MAX_WHOLE_DIGITS = 8
    }
}
