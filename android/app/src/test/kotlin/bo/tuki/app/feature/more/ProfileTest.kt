package bo.tuki.app.feature.more

import bo.tuki.app.feature.auth.domain.LogoutUseCase
import bo.tuki.app.feature.auth.domain.SessionClearer
import bo.tuki.app.feature.more.data.ProfileApi
import bo.tuki.app.feature.more.data.ProfileDto
import bo.tuki.app.feature.more.data.ProfileRepositoryImpl
import bo.tuki.app.feature.more.domain.GetProfileUseCase
import bo.tuki.app.feature.more.domain.ProfileError
import bo.tuki.app.feature.more.domain.ProfileRepository
import bo.tuki.app.feature.more.domain.ProfileResult
import bo.tuki.app.feature.more.domain.UserProfile
import bo.tuki.app.feature.more.ui.MoreViewModel
import bo.tuki.app.feature.more.ui.ProfileUiState
import bo.tuki.app.feature.more.ui.ProfileViewModel
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class ProfileTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `displayName y avatarInitial usan el nombre o caen al correo`() {
        val withName = UserProfile("u-1", "ana@tuki.test", "  ana rojas  ", "free")
        assertEquals("ana rojas", withName.displayName)
        assertEquals("A", withName.avatarInitial)

        val withoutName = UserProfile("u-2", "carlos@tuki.test", null, "free")
        assertEquals("carlos", withoutName.displayName)
        assertEquals("C", withoutName.avatarInitial)

        val blankName = UserProfile("u-3", "marta@tuki.test", "   ", "free")
        assertEquals("marta", blankName.displayName)
        assertEquals("M", blankName.avatarInitial)

        val emptyAll = UserProfile("u-4", "", "", "free")
        assertEquals("", emptyAll.displayName)
        assertEquals("T", emptyAll.avatarInitial)
    }

    @Test
    fun `repositorio mapea perfil exitoso`() = runBlocking {
        val dto = ProfileDto("u-1", "ana@tuki.test", "Ana Rojas", "free")
        val repository = ProfileRepositoryImpl(FakeProfileApi { Response.success(dto) }, json)

        val result = repository.getProfile()

        assertEquals(
            ProfileResult.Success(UserProfile("u-1", "ana@tuki.test", "Ana Rojas", "free")),
            result,
        )
    }

    @Test
    fun `repositorio mapea errores HTTP y de red`() = runBlocking {
        val unauthorizedRepo = ProfileRepositoryImpl(
            FakeProfileApi { errorResponse(401, """{"code":"unauthorized","status":401}""") },
            json,
        )
        assertEquals(
            ProfileResult.Failure(ProfileError.Unauthorized),
            unauthorizedRepo.getProfile(),
        )

        val unavailableRepo = ProfileRepositoryImpl(
            FakeProfileApi {
                errorResponse(503, """{"code":"service_unavailable","status":503}""")
            },
            json,
        )
        assertEquals(
            ProfileResult.Failure(ProfileError.ServiceUnavailable),
            unavailableRepo.getProfile(),
        )

        val networkRepo = ProfileRepositoryImpl(
            FakeProfileApi { throw IOException("sin internet") },
            json,
        )
        assertEquals(
            ProfileResult.Failure(ProfileError.NetworkError),
            networkRepo.getProfile(),
        )

        val unknownRepo = ProfileRepositoryImpl(
            FakeProfileApi { errorResponse(500, "no-json") },
            json,
        )
        assertEquals(
            ProfileResult.Failure(ProfileError.UnknownError),
            unknownRepo.getProfile(),
        )
    }

    @Test
    fun `profileViewModel muestra espera lenta y luego perfil`() {
        val gate = CompletableDeferred<ProfileResult>()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val vm = ProfileViewModel(
                getProfileUseCase = GetProfileUseCase(FakeRepository { gate.await() }),
                logoutUseCase = LogoutUseCase(FakeSessionClearer()),
                coroutineScope = scope,
                slowLoadingDelayMillis = 40L,
            )

            assertTrue(vm.uiState.value is ProfileUiState.Loading)
            assertFalse((vm.uiState.value as ProfileUiState.Loading).isSlow)

            runBlocking { delay(120L) }
            assertEquals(ProfileUiState.Loading(isSlow = true), vm.uiState.value)

            val profile = sampleProfile()
            gate.complete(ProfileResult.Success(profile))
            runBlocking { delay(50L) }
            assertEquals(ProfileUiState.Success(profile), vm.uiState.value)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `profileViewModel permite reintentar tras error y cerrar sesion`() {
        var attempts = 0
        val clearer = FakeSessionClearer()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = ProfileViewModel(
                getProfileUseCase = GetProfileUseCase(
                    FakeRepository {
                        attempts += 1
                        if (attempts == 1) {
                            ProfileResult.Failure(ProfileError.NetworkError)
                        } else {
                            ProfileResult.Success(sampleProfile())
                        }
                    },
                ),
                logoutUseCase = LogoutUseCase(clearer),
                coroutineScope = scope,
                slowLoadingDelayMillis = 10_000L,
            )

            assertEquals(ProfileUiState.Error(ProfileError.NetworkError), vm.uiState.value)

            vm.retry()
            assertEquals(ProfileUiState.Success(sampleProfile()), vm.uiState.value)
            assertEquals(2, attempts)

            vm.logout()
            assertTrue(clearer.cleared)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `moreViewModel carga perfil, reintenta y cierra sesion`() {
        var attempts = 0
        val clearer = FakeSessionClearer()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val vm = MoreViewModel(
                getProfileUseCase = GetProfileUseCase(
                    FakeRepository {
                        attempts += 1
                        if (attempts == 1) {
                            ProfileResult.Failure(ProfileError.ServiceUnavailable)
                        } else {
                            ProfileResult.Success(sampleProfile())
                        }
                    },
                ),
                logoutUseCase = LogoutUseCase(clearer),
                coroutineScope = scope,
            )

            assertEquals(
                ProfileUiState.Error(ProfileError.ServiceUnavailable),
                vm.profileState.value,
            )

            vm.retryProfile()
            assertEquals(ProfileUiState.Success(sampleProfile()), vm.profileState.value)
            assertEquals(2, attempts)

            vm.logout()
            assertTrue(clearer.cleared)
        } finally {
            scope.cancel()
        }
    }

    private fun sampleProfile() = UserProfile("u-1", "ana@tuki.test", "Ana Rojas", "free")

    private fun errorResponse(code: Int, body: String): Response<ProfileDto> = Response.error(
        code,
        body.toResponseBody("application/problem+json".toMediaType()),
    )

    private class FakeProfileApi(private val handler: suspend () -> Response<ProfileDto>) :
        ProfileApi {
        override suspend fun getMe(): Response<ProfileDto> = handler()
    }

    private class FakeRepository(private val handler: suspend () -> ProfileResult) :
        ProfileRepository {
        override suspend fun getProfile(): ProfileResult = handler()
    }

    private class FakeSessionClearer : SessionClearer {
        var cleared = false

        override fun clearSession() {
            cleared = true
        }
    }
}
