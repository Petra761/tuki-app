package bo.tuki.app.feature.movements.domain

import java.text.Normalizer

private val DIACRITICS = Regex("\\p{Mn}+")

// Busca por nota o categoría, sin distinguir tildes ni mayúsculas. Con varias palabras,
// tienen que estar todas, en cualquier orden. `movements` ya viene ordenado.
fun searchMovements(
    movements: List<Movement>,
    query: String,
    type: MovementType? = null,
    categoryIds: Set<String> = emptySet(),
): List<MovementDay> {
    val words = query.searchable().split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    return movements
        .filter { movement ->
            val text = "${movement.note.orEmpty()} ${movement.categoryName}".searchable()
            words.all { it in text }
        }
        .matching(type, categoryIds)
        .groupByDay()
}

private fun String.searchable(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(DIACRITICS, "").lowercase()
