package bo.tuki.app.feature.accounts.domain

import kotlin.math.abs

// Conversión entre el texto que ve la persona y los centavos que envía el backend.
// Bs 4.486,25 son 448625 centavos. Nunca se usa Double ni Float.
object MoneyCents {
    const val MAX_CENTS: Long = 9_999_999_999

    fun format(
        cents: Long,
        currencySymbol: String,
        showPositiveSign: Boolean = false,
    ): String {
        val negative = cents < 0
        val absolute = abs(cents)
        val whole = absolute / 100
        val fraction = absolute % 100
        val groupedWhole = whole.toString().reversed().chunked(3).joinToString(".").reversed()
        val sign = when {
            negative -> "− "
            showPositiveSign && cents > 0 -> "+ "
            else -> ""
        }
        return "$sign$currencySymbol $groupedWhole,${fraction.toString().padStart(2, '0')}"
    }

    // Un campo vacío equivale a cero. Se aceptan coma o punto decimal; los puntos
    // usados como separador de miles se descartan.
    fun parseToCents(text: String): Long? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0L

        var working = trimmed
        var sign = 1L
        when {
            working.startsWith('-') || working.startsWith('−') -> {
                sign = -1L
                working = working.drop(1)
            }
            working.startsWith('+') -> working = working.drop(1)
        }

        val cleaned = working
            .replace(Regex("""[\s\u00A0]"""), "")
            .replace("Bs", "", ignoreCase = true)

        val lastDot = cleaned.lastIndexOf('.')
        val lastComma = cleaned.lastIndexOf(',')
        val decimalIndex = when {
            lastDot >= 0 && lastComma >= 0 -> maxOf(lastDot, lastComma)
            lastComma >= 0 -> lastComma
            lastDot >= 0 && cleaned.length - lastDot - 1 in 1..2 -> lastDot
            else -> -1
        }

        val normalized = if (decimalIndex >= 0) {
            val whole = cleaned.take(decimalIndex).replace(".", "").replace(",", "")
            val fraction = cleaned.drop(decimalIndex + 1).replace(".", "").replace(",", "")
            "$whole,$fraction"
        } else {
            cleaned.replace(".", "").replace(",", "")
        }

        val parts = normalized.split(',')
        val wholePart = parts[0].ifEmpty { "0" }
        val fractionPart = (parts.getOrNull(1) ?: "").take(2).padEnd(2, '0')
        if (wholePart.any { !it.isDigit() } || fractionPart.any { !it.isDigit() }) return null

        val wholeCents = wholePart.toLongOrNull() ?: return null
        val fractionCents = fractionPart.toLongOrNull() ?: return null
        return sign * (wholeCents * 100 + fractionCents)
    }
}
