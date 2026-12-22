package bo.tuki.app.feature.auth.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Endpoints adicionales de acceso (TK-62 y TK-66), separados de AuthApi para mantener los tests.
interface AuthAccountApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<SessionDto>

    @POST("auth/google")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequestDto): Response<SessionDto>

    @POST("auth/github")
    suspend fun loginWithGitHub(@Body request: GitHubLoginRequestDto): Response<SessionDto>
}
