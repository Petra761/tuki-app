package bo.tuki.app.feature.accounts.data

import bo.tuki.app.feature.accounts.domain.AccountKind
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import java.io.IOException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import retrofit2.Response

private fun <T> errorResponse(status: Int, jsonBody: String): Response<T> =
    Response.error(status, jsonBody.toResponseBody("application/problem+json".toMediaType()))

private fun sampleDto(
    id: String = "id-1",
    name: String = "Efectivo",
    kind: String = "cash",
    initialBalanceCents: Long = 0L,
    balanceCents: Long = 45_000L,
    includeInTotal: Boolean = true,
    archived: Boolean = true,
) = AccountDto(
    id = id,
    name = name,
    kind = kind,
    initialBalanceCents = initialBalanceCents,
    balanceCents = balanceCents,
    includeInTotal = includeInTotal,
    archived = archived,
    createdAt = "2026-12-15T00:00:00Z",
)

class AccountsRepositoryImplTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `lista y mapea cuentas con el tipo correcto`() = runBlocking {
        val dto =
            sampleDto(kind = "digital_wallet", balanceCents = -62_000L, includeInTotal = false)
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(listHandler = { Response.success(AccountListDto(listOf(dto))) }),
            json,
        )

        val result = repository.listAccounts() as AccountsResult.Success

        val account = result.value.single()
        assertEquals("id-1", account.id)
        assertEquals(AccountKind.DIGITAL_WALLET, account.kind)
        assertEquals(-62_000L, account.balanceCents)
        assertFalse(account.includeInTotal)
        assertEquals(true, account.archived)
    }

    @Test
    fun `crea enviando el codigo de tipo y los centavos`() = runBlocking {
        var sent: CreateAccountRequestDto? = null
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(
                createHandler = { request ->
                    sent = request
                    Response.success(sampleDto(name = request.name, kind = request.kind))
                },
            ),
            json,
        )

        val result = repository.createAccount(
            NewAccountInput("Ahorro", AccountKind.CASH, 1_250L, false),
        )

        assertTrueSuccess(result)
        assertEquals("cash", sent?.kind)
        assertEquals(1_250L, sent?.initialBalanceCents)
        assertEquals(false, sent?.includeInTotal)
    }

    @Test
    fun `edita sin enviar saldo inicial`() = runBlocking {
        var sent: UpdateAccountRequestDto? = null
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(
                updateHandler = { _, request ->
                    sent = request
                    Response.success(sampleDto())
                },
            ),
            json,
        )

        val result = repository.updateAccount(
            "id-1",
            UpdateAccountInput("Tarjeta", AccountKind.CARD, true),
        )

        assertTrueSuccess(result)
        assertEquals("card", sent?.kind)
        assertEquals(true, sent?.includeInTotal)
    }

    @Test
    fun `traduce duplicate_name`() = runBlocking {
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(
                createHandler = {
                    errorResponse<AccountDto>(
                        409,
                        """{"status":409,"code":"duplicate_name","title":"Ya tienes una cuenta activa con ese nombre."}""",
                    )
                },
            ),
            json,
        )

        assertEquals(
            AccountsResult.Failure(AccountsError.DuplicateName),
            repository.createAccount(NewAccountInput("Efectivo", AccountKind.CASH, 0L, true)),
        )
    }

    @Test
    fun `traduce validation_error conservando los errores por campo`() = runBlocking {
        val body = """
            {"status":400,"code":"validation_error","errors":{"name":["El nombre es obligatorio."]}}
        """.trimIndent()
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(
                createHandler = { errorResponse<AccountDto>(400, body) },
            ),
            json,
        )

        val result = repository.createAccount(NewAccountInput(" ", AccountKind.CASH, 0L, true))

        assertEquals(
            AccountsResult.Failure(
                AccountsError.Validation(mapOf("name" to "El nombre es obligatorio.")),
            ),
            result,
        )
    }

    @Test
    fun `traduce not_found y unauthorized al obtener una cuenta`() = runBlocking {
        val notFound = AccountsRepositoryImpl(
            FakeAccountsApi(
                getHandler = {
                    errorResponse<AccountDto>(404, """{"status":404,"code":"not_found"}""")
                },
            ),
            json,
        )
        val unauthorized = AccountsRepositoryImpl(
            FakeAccountsApi(
                getHandler = {
                    errorResponse<AccountDto>(401, """{"status":401,"code":"unauthorized"}""")
                },
            ),
            json,
        )

        assertEquals(
            AccountsResult.Failure(AccountsError.NotFound),
            notFound.getAccount("otro-tenant"),
        )
        assertEquals(
            AccountsResult.Failure(AccountsError.Unauthorized),
            unauthorized.getAccount("id-1"),
        )
    }

    @Test
    fun `traduce service_unavailable por code y por estado`() = runBlocking {
        val withCode = AccountsRepositoryImpl(
            FakeAccountsApi(
                listHandler = {
                    errorResponse<AccountListDto>(
                        503,
                        """{"status":503,"code":"service_unavailable"}""",
                    )
                },
            ),
            json,
        )
        val withoutCode = AccountsRepositoryImpl(
            FakeAccountsApi(
                listHandler = { errorResponse<AccountListDto>(502, "no-es-json") },
            ),
            json,
        )

        assertEquals(
            AccountsResult.Failure(AccountsError.ServiceUnavailable),
            withCode.listAccounts(),
        )
        assertEquals(
            AccountsResult.Failure(AccountsError.ServiceUnavailable),
            withoutCode.listAccounts(),
        )
    }

    @Test
    fun `traduce IOException a Network y codigo desconocido a Unknown`() = runBlocking {
        val noNetwork = AccountsRepositoryImpl(
            FakeAccountsApi(listHandler = { throw IOException("sin red") }),
            json,
        )
        val unknownCode = AccountsRepositoryImpl(
            FakeAccountsApi(
                listHandler = {
                    errorResponse<AccountListDto>(418, """{"status":418,"code":"otro"}""")
                },
            ),
            json,
        )

        assertEquals(AccountsResult.Failure(AccountsError.Network), noNetwork.listAccounts())
        assertEquals(AccountsResult.Failure(AccountsError.Unknown), unknownCode.listAccounts())
    }

    @Test
    fun `lee el balance total del resumen`() = runBlocking {
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(
                totalHandler = { Response.success(TotalBalanceDto(123_456L)) },
            ),
            json,
        )

        assertEquals(
            AccountsResult.Success(123_456L),
            repository.getTotalBalance(),
        )
    }

    @Test
    fun `archiva con 204 sin cuerpo`() = runBlocking {
        val repository = AccountsRepositoryImpl(
            FakeAccountsApi(archiveHandler = { Response.success(Unit) }),
            json,
        )

        assertEquals(AccountsResult.Success(Unit), repository.archiveAccount("id-1"))
    }

    private fun assertTrueSuccess(result: AccountsResult<*>) {
        org.junit.Assert.assertTrue(result is AccountsResult.Success)
    }

    private class FakeAccountsApi(
        val listHandler: suspend () -> Response<AccountListDto> = {
            Response.success(AccountListDto(emptyList()))
        },
        val totalHandler: suspend () -> Response<TotalBalanceDto> = {
            Response.success(TotalBalanceDto(0L))
        },
        val getHandler: suspend (
            String,
        ) -> Response<AccountDto> = { Response.success(sampleDto()) },
        val createHandler: suspend (CreateAccountRequestDto) -> Response<AccountDto> = {
            Response.success(sampleDto())
        },
        val updateHandler: suspend (
            String,
            UpdateAccountRequestDto,
        ) -> Response<AccountDto> = { _, _ ->
            Response.success(sampleDto())
        },
        val archiveHandler: suspend (String) -> Response<Unit> = { Response.success(Unit) },
    ) : AccountsApi {
        override suspend fun listAccounts(): Response<AccountListDto> = listHandler()

        override suspend fun getTotalBalance(): Response<TotalBalanceDto> = totalHandler()

        override suspend fun getAccount(accountId: String): Response<AccountDto> =
            getHandler(accountId)

        override suspend fun createAccount(request: CreateAccountRequestDto): Response<AccountDto> =
            createHandler(request)

        override suspend fun updateAccount(
            accountId: String,
            request: UpdateAccountRequestDto,
        ): Response<AccountDto> = updateHandler(accountId, request)

        override suspend fun archiveAccount(accountId: String): Response<Unit> =
            archiveHandler(accountId)
    }
}
