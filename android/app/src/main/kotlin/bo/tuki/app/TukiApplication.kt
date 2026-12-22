package bo.tuki.app

import android.app.Application
import bo.tuki.app.core.network.networkModule
import bo.tuki.app.core.offline.offlineModule
import bo.tuki.app.feature.accounts.data.accountsModule
import bo.tuki.app.feature.auth.data.authModule
import bo.tuki.app.feature.categories.data.categoriesModule
import bo.tuki.app.feature.home.data.homeModule
import bo.tuki.app.feature.more.data.moreModule
import bo.tuki.app.feature.movements.data.movementsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

// Arranca la inyección de dependencias (Koin) al abrir la app. Cada módulo de
// feature agrega aquí su lista de dependencias.
class TukiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TukiApplication)
            modules(
                networkModule,
                offlineModule,
                authModule,
                accountsModule,
                categoriesModule,
                homeModule,
                moreModule,
                movementsModule,
            )
        }
    }
}
