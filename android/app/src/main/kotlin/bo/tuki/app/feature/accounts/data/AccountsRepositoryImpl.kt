package bo.tuki.app.feature.accounts.data

import bo.tuki.app.core.network.parseProblemDetails
import bo.tuki.app.feature.accounts.domain.Account
import bo.tuki.app.feature.accounts.domain.AccountsError
import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.AccountsResult
import bo.tuki.app.feature.accounts.domain.NewAccountInput
import bo.tuki.app.feature.accounts.domain.UpdateAccountInput
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

// Implementación de AccountsRepository contra el Gateway (/api/v1/accounts y
// /api/v1/summary/balance). Los errores se traducen desde ProblemDetails.code.
class AccountsRepositoryImpl(
    private val accountsApi: AccountsApi,
    private val json: Json,
) : AccountsRepository {
    override suspend fun listAccounts(): AccountsResult<List<Account>> =
        request({ accountsApi.listAccounts() }) { list ->
            list?.items?.map { it.toDomain() }
        }

    override suspend fun getTotalBalance(): AccountsResult<Long> =
        request({ accountsApi.getTotalBalance() }) { it?.totalBalanceCents }

    override suspend fun getAccount(accountId: String): AccountsResult<Account> =
        request({ accountsApi.getAccount(accountId) }) { it?.toDomain() }

    override suspend fun createAccount(input: NewAccountInput): AccountsResult<Account> =
        request({
            accountsApi.createAccount(
                request = CreateAccountRequestDto(
                    name = input.name,
                    kind = input.kind.code,
                    initialBalanceCents = input.initialBalanceCents,
                    includeInTotal = input.includeInTotal,
                ),
            )
        }) { it?.toDomain() }

    override suspend fun updateAccount(
        accountId: String,
        input: UpdateAccountInput,
    ): AccountsResult<Account> =
        request({
            accountsApi.updateAccount(
                accountId = accountId,
                request = UpdateAccountRequestDto(
                    name = input.name,
                    kind = input.kind.code,
                    includeInTotal = input.includeInTotal,
                ),
            )
        }) { it?.toDomain() }

    override suspend fun archiveAccount(accountId: String): AccountsResult<Unit> =
        request({ accountsApi.archiveAccount(accountId) }) { Unit }

    private suspend fun <T, R> request(
        call: suspend () -> Response<T>,
        mapBody: (T?) -> R?,
    ): AccountsResult<R> =
        try {
            val response = call()
            if (response.isSuccessful) {
                val value = mapBody(response.body())
                if (value != null) {
                    AccountsResult.Success(value)
                } else {
                    AccountsResult.Failure(AccountsError.Unknown)
                }
            } else {
                AccountsResult.Failure(mapHttpError(response))
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            AccountsResult.Failure(AccountsError.Network)
        } catch (_: Exception) {
            AccountsResult.Failure(AccountsError.Unknown)
        }

    private fun <T> mapHttpError(response: Response<T>): AccountsError {
        val rawError = runCatching { response.errorBody()?.string() }.getOrNull()
        val problem = parseProblemDetails(json, rawError)

        return when (problem?.code) {
            CODE_VALIDATION_ERROR -> AccountsError.Validation(
                problem.errors.mapValues { (_, messages) -> messages.firstOrNull().orEmpty() },
            )
            CODE_DUPLICATE_NAME -> AccountsError.DuplicateName
            CODE_NOT_FOUND -> AccountsError.NotFound
            CODE_UNAUTHORIZED -> AccountsError.Unauthorized
            CODE_SERVICE_UNAVAILABLE -> AccountsError.ServiceUnavailable
            else -> when (response.code()) {
                400 -> AccountsError.Validation(emptyMap())
                401 -> AccountsError.Unauthorized
                404 -> AccountsError.NotFound
                409 -> AccountsError.DuplicateName
                502, 503, 504 -> AccountsError.ServiceUnavailable
                else -> AccountsError.Unknown
            }
        }
    }

    private companion object {
        const val CODE_VALIDATION_ERROR = "validation_error"
        const val CODE_DUPLICATE_NAME = "duplicate_name"
        const val CODE_NOT_FOUND = "not_found"
        const val CODE_UNAUTHORIZED = "unauthorized"
        const val CODE_SERVICE_UNAVAILABLE = "service_unavailable"
    }
}
