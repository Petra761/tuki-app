package bo.tuki.app.core.offline

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit

// Dependencias locales para el modo offline y la sincronización manual.
val offlineModule = module {
    single<TukiDatabase> {
        Room.databaseBuilder(
            androidContext(),
            TukiDatabase::class.java,
            "tuki_offline.db",
        ).addMigrations(MIGRATION_1_2).build()
    }
    single { get<TukiDatabase>().accountDao() }
    single { get<TukiDatabase>().categoryDao() }
    single { get<TukiDatabase>().movementDao() }
    single { get<TukiDatabase>().profileDao() }
    single { get<TukiDatabase>().pendingOperationDao() }
    single { get<TukiDatabase>().syncMetaDao() }
    single { RejectedChanges(database = get(), syncCoordinator = get(), json = get()) }
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
    single<SyncApi> { get<Retrofit>().create(SyncApi::class.java) }
    single {
        SyncCoordinator(
            database = get(),
            syncApi = get(),
            connectivity = get(),
            sessionManager = get(),
            json = get(),
        )
    }
}
