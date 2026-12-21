package bo.tuki.app.feature.accounts.data

import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.ArchiveAccountUseCase
import bo.tuki.app.feature.accounts.domain.CreateAccountUseCase
import bo.tuki.app.feature.accounts.domain.GetAccountUseCase
import bo.tuki.app.feature.accounts.domain.GetTotalBalanceUseCase
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.accounts.domain.UpdateAccountUseCase
import org.koin.dsl.module
import retrofit2.Retrofit

// Dependencias de gestión de cuentas. Las pantallas y sus ViewModels llegan en TK-68.
val accountsModule = module {
    single<AccountsApi> { get<Retrofit>().create(AccountsApi::class.java) }
    single<AccountsRepository> { AccountsRepositoryImpl(accountsApi = get(), json = get()) }
    factory { ListAccountsUseCase(accountsRepository = get()) }
    factory { GetTotalBalanceUseCase(accountsRepository = get()) }
    factory { GetAccountUseCase(accountsRepository = get()) }
    factory { CreateAccountUseCase(accountsRepository = get()) }
    factory { UpdateAccountUseCase(accountsRepository = get()) }
    factory { ArchiveAccountUseCase(accountsRepository = get()) }
}
