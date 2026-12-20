package bo.tuki.app.core.network

import bo.tuki.app.BuildConfig
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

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
            // Render Free duerme el servicio sin uso; despertar Gateway e Identity juntos
            // puede superar los 30 s.
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .apply {
                // getOrNull mantiene compatible NetworkModuleTest, que carga solo este módulo.
                getOrNull<SessionManager>()?.let { sessionManager ->
                    addInterceptor(AuthInterceptor(sessionManager))
                }
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            // Solo método, ruta, código y duración. El cuerpo no se registra:
                            // en el inicio de sesión lleva la contraseña y el token.
                            level = HttpLoggingInterceptor.Level.BASIC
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
