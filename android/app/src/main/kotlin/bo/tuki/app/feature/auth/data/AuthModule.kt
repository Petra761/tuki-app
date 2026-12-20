package bo.tuki.app.feature.auth.data

import bo.tuki.app.core.network.SessionManager
import bo.tuki.app.feature.auth.domain.AuthRepository
import bo.tuki.app.feature.auth.domain.GoogleAuthRepository
import bo.tuki.app.feature.auth.domain.LoginUseCase
import bo.tuki.app.feature.auth.domain.LoginWithGoogleUseCase
import bo.tuki.app.feature.auth.domain.LogoutUseCase
import bo.tuki.app.feature.auth.domain.RegisterRepository
import bo.tuki.app.feature.auth.domain.RegisterUseCase
import bo.tuki.app.feature.auth.domain.SessionClearer
import bo.tuki.app.feature.auth.domain.SessionObserver
import bo.tuki.app.feature.auth.domain.SessionStorage
import bo.tuki.app.feature.auth.ui.LoginViewModel
import bo.tuki.app.feature.auth.ui.WelcomeViewModel
import bo.tuki.app.feature.more.ui.MoreViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.binds
import org.koin.dsl.module
import retrofit2.Retrofit

// Dependencias de acceso (bienvenida, login, registro, Google y cierre de sesión).
val authModule = module {
    single<SessionStorage> { SharedPreferencesSessionStorage(androidContext()) }
    single { SessionManager(storage = get()) } binds arrayOf(
        SessionObserver::class,
        SessionClearer::class,
    )
    single<AuthApi> { get<Retrofit>().create(AuthApi::class.java) }
    single<AuthAccountApi> { get<Retrofit>().create(AuthAccountApi::class.java) }
    single<AuthRepository> { AuthRepositoryImpl(authApi = get(), json = get()) }
    single { AuthAccountRepositoryImpl(authAccountApi = get(), json = get()) } binds arrayOf(
        RegisterRepository::class,
        GoogleAuthRepository::class,
    )
    single { GoogleIdTokenClient() }
    factory { LoginUseCase(authRepository = get(), sessionObserver = get()) }
    factory { RegisterUseCase(registerRepository = get(), sessionObserver = get()) }
    factory { LoginWithGoogleUseCase(googleAuthRepository = get(), sessionObserver = get()) }
    factory { LogoutUseCase(sessionClearer = get()) }
    viewModel { WelcomeViewModel(loginWithGoogleUseCase = get()) }
    viewModel {
        LoginViewModel(
            loginUseCase = get(),
            registerUseCase = get(),
            loginWithGoogleUseCase = get(),
        )
    }
    viewModel { MoreViewModel(logoutUseCase = get()) }
}
