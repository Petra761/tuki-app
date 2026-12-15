package bo.tuki.app.core.network

import bo.tuki.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

// Cliente HTTP compartido para hablar con el Gateway. Cada módulo pide su interfaz
// de Retrofit con get<Retrofit>().create(MiApi::class.java).
val networkModule = module {
    single {
        Json {
            // El backend puede sumar campos sin romper versiones anteriores de la app.
            ignoreUnknownKeys = true
        }
    }

    single {
        OkHttpClient.Builder()
            // Render Free duerme el servicio sin uso; el primer pedido tarda en despertar.
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                            // El token de sesión nunca se escribe en el registro.
                            redactHeader("Authorization")
                        },
                    )
                }
            }
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }
}
