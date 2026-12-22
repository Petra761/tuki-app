package bo.tuki.app.feature.categories.domain

import bo.tuki.app.feature.movements.domain.MovementType

data class Category(
    val id: String,
    val name: String,
    val type: MovementType,
    val icon: String,
    val monthMovementCount: Int,
)

data class CategoryDraft(
    val id: String? = null,
    val name: String = "",
    val type: MovementType,
    val icon: String = "",
)

enum class CategoryError { INVALID, DUPLICATE, IN_USE, NETWORK, UNKNOWN, MISSING }

class CategoryFailure(val reason: CategoryError, val count: Int? = null) : Exception()

interface CategoryRepository {
    suspend fun list(): List<Category>
    suspend fun save(draft: CategoryDraft): Category
    suspend fun delete(id: String)
}

class ManageCategories(private val repository: CategoryRepository) {
    suspend fun list() = repository.list()

    suspend fun save(draft: CategoryDraft): Category {
        val name = draft.name.trim()
        if (name.length !in 1..30 || draft.icon.isBlank()) {
            throw CategoryFailure(CategoryError.INVALID)
        }
        return repository.save(draft.copy(name = name))
    }

    // El conteo mensual no sirve para decidir si hay movimientos anteriores.
    suspend fun delete(id: String) = repository.delete(id)
}
