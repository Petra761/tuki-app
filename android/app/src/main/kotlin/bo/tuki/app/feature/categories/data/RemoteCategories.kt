package bo.tuki.app.feature.categories.data

import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.categories.domain.CategoryFailure
import bo.tuki.app.feature.categories.domain.CategoryRepository
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.categories.ui.CategoriesViewModel
import bo.tuki.app.feature.movements.domain.MovementType
import java.io.IOException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

val categoriesModule = module {
    single { get<Retrofit>().create(CategoriesApi::class.java) }
    single<CategoryRepository> {
        OfflineFirstCategories(
            categoryDao = get(),
            accountDao = get(),
            movementDao = get(),
            syncCoordinator = get(),
        )
    }
    factory { ManageCategories(get()) }
    viewModel { CategoriesViewModel(get()) }
}

@Serializable
internal data class CategoryPage(val items: List<CategoryDto>)

@Serializable
internal data class CategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val icon: String,
    val monthMovementCount: Int,
) {
    fun model(): Category {
        val kind = MovementType.entries.firstOrNull { it.name.equals(type, ignoreCase = true) }
            ?: throw CategoryFailure(CategoryError.UNKNOWN)
        return Category(id, name, kind, icon, monthMovementCount)
    }
}

// El serializador compartido omite el valor predeterminado de type al editar.
@Serializable
internal data class CategoryBody(val name: String, val icon: String, val type: String? = null)

@Serializable
private data class CategoryProblem(val code: String? = null, val movementCount: Int? = null)

internal interface CategoriesApi {
    @GET("categories")
    suspend fun list(): Response<CategoryPage>

    @POST("categories")
    suspend fun create(@Body body: CategoryBody): Response<CategoryDto>

    @PUT("categories/{id}")
    suspend fun update(@Path("id") id: String, @Body body: CategoryBody): Response<CategoryDto>

    @DELETE("categories/{id}")
    suspend fun delete(@Path("id") id: String): Response<Unit>
}

internal fun categoryFailure(json: Json, status: Int, raw: String): CategoryFailure {
    val problem = try {
        json.decodeFromString<CategoryProblem>(raw)
    } catch (_: SerializationException) {
        null
    }
    val reason = when {
        problem?.code == "duplicate_name" -> CategoryError.DUPLICATE
        problem?.code == "category_in_use" -> CategoryError.IN_USE
        status == 404 -> CategoryError.MISSING
        status == 400 -> CategoryError.INVALID
        else -> CategoryError.UNKNOWN
    }
    return CategoryFailure(reason, problem?.movementCount)
}

internal class RemoteCategories(private val api: CategoriesApi, private val json: Json) :
    CategoryRepository {
    override suspend fun list() = request { api.list() }.items.map { it.model() }

    override suspend fun save(draft: CategoryDraft): Category {
        val body = CategoryBody(draft.name, draft.icon)
        val id = draft.id
        return request {
            if (id == null) {
                api.create(body.copy(type = draft.type.name.lowercase()))
            } else {
                api.update(id, body)
            }
        }.model()
    }

    override suspend fun delete(id: String) {
        checked { api.delete(id) }
    }

    private suspend fun <T> request(call: suspend () -> Response<T>): T =
        checked(call).body() ?: throw CategoryFailure(CategoryError.UNKNOWN)

    private suspend fun <T> checked(call: suspend () -> Response<T>): Response<T> {
        try {
            val response = call()
            if (!response.isSuccessful) {
                throw categoryFailure(
                    json,
                    response.code(),
                    response.errorBody()?.string().orEmpty(),
                )
            }
            return response
        } catch (_: IOException) {
            throw CategoryFailure(CategoryError.NETWORK)
        } catch (_: SerializationException) {
            throw CategoryFailure(CategoryError.UNKNOWN)
        }
    }
}
