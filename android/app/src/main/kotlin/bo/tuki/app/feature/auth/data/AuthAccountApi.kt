package bo.tuki.app.feature.auth.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Endpoints adicionales de acceso (TK-62), separados de AuthApi para mantener intactos los tests.
interface AuthAccountApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<SessionDto>

    @POST("auth/google")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequestDto): Response<SessionDto>
}
