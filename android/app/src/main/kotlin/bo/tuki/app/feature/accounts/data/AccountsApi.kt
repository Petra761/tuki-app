package bo.tuki.app.feature.accounts.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Rutas relativas a /api/v1/, que ya viene en BuildConfig.API_BASE_URL.
interface AccountsApi {
    @GET("accounts")
    suspend fun listAccounts(): Response<AccountListDto>

    @POST("accounts")
    suspend fun createAccount(@Body request: CreateAccountRequestDto): Response<AccountDto>

    @GET("accounts/{accountId}")
    suspend fun getAccount(@Path("accountId") accountId: String): Response<AccountDto>

    @PUT("accounts/{accountId}")
    suspend fun updateAccount(
        @Path("accountId") accountId: String,
        @Body request: UpdateAccountRequestDto,
    ): Response<AccountDto>

    @POST("accounts/{accountId}/archive")
    suspend fun archiveAccount(@Path("accountId") accountId: String): Response<Unit>

    @GET("summary/balance")
    suspend fun getTotalBalance(): Response<TotalBalanceDto>
}
