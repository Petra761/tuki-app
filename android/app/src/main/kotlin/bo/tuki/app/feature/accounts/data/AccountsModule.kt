package bo.tuki.app.feature.accounts.data

import bo.tuki.app.feature.accounts.domain.AccountsRepository
import bo.tuki.app.feature.accounts.domain.ArchiveAccountUseCase
import bo.tuki.app.feature.accounts.domain.CreateAccountUseCase
import bo.tuki.app.feature.accounts.domain.GetAccountUseCase
import bo.tuki.app.feature.accounts.domain.GetTotalBalanceUseCase
import bo.tuki.app.feature.accounts.domain.ListAccountsUseCase
import bo.tuki.app.feature.accounts.domain.UpdateAccountUseCase
import bo.tuki.app.feature.accounts.ui.AccountsViewModel
import bo.tuki.app.feature.accounts.ui.EditAccountViewModel
import bo.tuki.app.feature.accounts.ui.NewAccountViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

// Dependencias de gestión de cuentas: API, repositorio, casos de uso y la lista.
val accountsModule = module {
    single<AccountsApi> { get<Retrofit>().create(AccountsApi::class.java) }
    single<AccountsRepository> {
        OfflineFirstAccounts(accountDao = get(), movementDao = get(), syncCoordinator = get())
    }
    factory { ListAccountsUseCase(accountsRepository = get()) }
    factory { GetTotalBalanceUseCase(accountsRepository = get()) }
    factory { GetAccountUseCase(accountsRepository = get()) }
    factory { CreateAccountUseCase(accountsRepository = get()) }
    factory { UpdateAccountUseCase(accountsRepository = get()) }
    factory { ArchiveAccountUseCase(accountsRepository = get()) }
    viewModel { AccountsViewModel(listAccountsUseCase = get(), getTotalBalanceUseCase = get()) }
    viewModel { NewAccountViewModel(createAccountUseCase = get()) }
    viewModel {
        EditAccountViewModel(
            getAccountUseCase = get(),
            updateAccountUseCase = get(),
            archiveAccountUseCase = get(),
        )
    }
}
