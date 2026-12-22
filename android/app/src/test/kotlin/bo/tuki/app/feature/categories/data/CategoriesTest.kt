package bo.tuki.app.feature.categories.data

import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.categories.domain.CategoryFailure
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.movements.domain.MovementType
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response

class CategoriesTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val api = FakeApi()
    private val manage = ManageCategories(RemoteCategories(api, json))
    private val draft =
        CategoryDraft(name = "  Café  ", type = MovementType.EXPENSE, icon = "coffee")

    @Test
    fun listMapsMonthCountAndType() = runBlocking {
        val item = manage.list().single()
        assertEquals(MovementType.EXPENSE, item.type)
        assertEquals(3, item.monthMovementCount)
    }

    @Test
    fun createTrimsNameAndSendsType() = runBlocking {
        manage.save(draft)
        assertEquals(CategoryBody("Café", "coffee", "expense"), api.sent)
    }

    @Test
    fun updateOmitsType() = runBlocking {
        manage.save(draft.copy(id = "a"))
        assertEquals("a", api.target)
        assertFalse(json.encodeToString(requireNotNull(api.sent)).contains("type"))
    }

    @Test
    fun invalidDraftNeverReachesApi() = runBlocking {
        for (value in listOf(
            draft.copy(name = " "),
            draft.copy(name = "x".repeat(31)),
            draft.copy(icon = ""),
        )) {
            val failure = runCatching { manage.save(value) }.exceptionOrNull()
            assertEquals(CategoryError.INVALID, (failure as CategoryFailure).reason)
        }
        assertNull(api.sent)
    }

    @Test
    fun deleteAcceptsEmptyBody() = runBlocking {
        manage.delete("a")
        assertEquals("a", api.target)
    }

    @Test
    fun blockedUsesAllMovements() {
        val error =
            categoryFailure(
                json,
                409,
                """{"code":"category_in_use","movementCount":18,"status":409}""",
            )
        assertEquals(CategoryError.IN_USE, error.reason)
        assertEquals(18, error.count ?: -1)
    }

    @Test
    fun duplicateIsDistinctFromUnknownConflict() {
        val error = categoryFailure(json, 409, """{"code":"duplicate_name"}""")
        assertEquals(CategoryError.DUPLICATE, error.reason)
        assertEquals(CategoryError.UNKNOWN, categoryFailure(json, 409, "invalid").reason)
    }

    private class FakeApi : CategoriesApi {
        val entry = CategoryDto("a", "Café", "expense", "coffee", 3)
        var sent: CategoryBody? = null
        var target: String? = null

        override suspend fun list(): Response<CategoryPage> =
            Response.success(CategoryPage(listOf(entry)))

        override suspend fun create(body: CategoryBody): Response<CategoryDto> {
            sent = body
            return Response.success(201, entry)
        }

        override suspend fun update(id: String, body: CategoryBody): Response<CategoryDto> {
            target = id
            sent = body
            return Response.success(entry)
        }

        override suspend fun delete(id: String): Response<Unit> {
            target = id
            return Response.success<Unit>(204, null)
        }
    }
}
