package bo.tuki.app.feature.more.data

import bo.tuki.app.core.network.parseProblemDetails
import bo.tuki.app.feature.more.domain.GetProfileUseCase
import bo.tuki.app.feature.more.domain.ProfileError
import bo.tuki.app.feature.more.domain.ProfileRepository
import bo.tuki.app.feature.more.domain.ProfileResult
import bo.tuki.app.feature.more.domain.UserProfile
import bo.tuki.app.feature.more.ui.MoreViewModel
import bo.tuki.app.feature.more.ui.ProfileViewModel
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET

// Dependencias de la pestaña Más y la pantalla Perfil y ajustes (TK-85).
val moreModule = module {
    single<ProfileApi> { get<Retrofit>().create(ProfileApi::class.java) }
    single<ProfileRepository> { ProfileRepositoryImpl(profileApi = get(), json = get()) }
    factory { GetProfileUseCase(repository = get()) }
    viewModel { MoreViewModel(getProfileUseCase = get(), logoutUseCase = get()) }
    viewModel { ProfileViewModel(getProfileUseCase = get(), logoutUseCase = get()) }
}

@Serializable
data class ProfileDto(
    val id: String,
    val email: String,
    val name: String? = null,
    val plan: String,
) {
    fun toDomain(): UserProfile = UserProfile(
        id = id,
        email = email,
        name = name,
        plan = plan,
    )
}

interface ProfileApi {
    @GET("me")
    suspend fun getMe(): Response<ProfileDto>
}

// Implementación de ProfileRepository contra GET /api/v1/me.
class ProfileRepositoryImpl(private val profileApi: ProfileApi, private val json: Json) :
    ProfileRepository {
    override suspend fun getProfile(): ProfileResult {
        val response = try {
            profileApi.getMe()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            return ProfileResult.Failure(ProfileError.NetworkError)
        } catch (_: Exception) {
            return ProfileResult.Failure(ProfileError.UnknownError)
        }

        return if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ProfileResult.Success(body.toDomain())
            } else {
                ProfileResult.Failure(ProfileError.UnknownError)
            }
        } else {
            ProfileResult.Failure(mapHttpError(response))
        }
    }

    private fun mapHttpError(response: Response<ProfileDto>): ProfileError {
        val rawError = runCatching { response.errorBody()?.string() }.getOrNull()
        val problem = parseProblemDetails(json, rawError)

        return when (problem?.code) {
            CODE_UNAUTHORIZED -> ProfileError.Unauthorized

            CODE_SERVICE_UNAVAILABLE -> ProfileError.ServiceUnavailable

            else -> when (response.code()) {
                HTTP_UNAUTHORIZED -> ProfileError.Unauthorized
                502, 503, 504 -> ProfileError.ServiceUnavailable
                else -> ProfileError.UnknownError
            }
        }
    }

    private companion object {
        const val CODE_UNAUTHORIZED = "unauthorized"
        const val CODE_SERVICE_UNAVAILABLE = "service_unavailable"
        const val HTTP_UNAUTHORIZED = 401
    }
}
