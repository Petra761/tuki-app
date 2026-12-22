package bo.tuki.app.feature.home.data

import bo.tuki.app.feature.home.domain.CategoryTotal
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.HomeRepository
import bo.tuki.app.feature.home.domain.RecentMovement
import bo.tuki.app.feature.home.ui.HomeViewModel
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

val homeModule = module {
    single { get<Retrofit>().create(HomeApi::class.java) }
    single<HomeRepository> {
        OfflineFirstHome(
            accountDao = get(),
            movementDao = get(),
            profileDao = get(),
            syncCoordinator = get(),
        )
    }
    viewModel { HomeViewModel(get()) }
}

internal interface HomeApi {
    @GET("summary/balance")
    suspend fun balance(): BalanceDto

    @GET("summary/month")
    suspend fun summary(@Query("month") month: String): MonthDto

    @GET("movements")
    suspend fun recent(@Query("limit") limit: Int): RecentDto

    @GET("me")
    suspend fun profile(): ProfileDto
}

@Serializable
internal data class ProfileDto(val name: String? = null)

@Serializable
internal data class BalanceDto(val totalBalanceCents: Long)

@Serializable
internal data class MonthDto(
    val incomeCents: Long,
    val expenseCents: Long,
    val netCents: Long,
    val byCategory: List<TotalDto>,
)

@Serializable
internal data class TotalDto(val name: String, val type: String, val totalCents: Long)

@Serializable
internal data class RecentDto(val items: List<EntryDto>)

@Serializable
internal data class EntryDto(
    val id: String,
    val note: String? = null,
    val categoryName: String,
    val categoryIcon: String,
    val date: String,
    val type: String,
    val amountCents: Long,
)

internal class RemoteHome(private val api: HomeApi) : HomeRepository {
    override suspend fun load(month: YearMonth): Dashboard = coroutineScope {
        // Finance ya excluye del saldo las cuentas archivadas y las no incluidas.
        val balance = async { api.balance().totalBalanceCents }
        val recent = async { api.recent(5).items }
        val profile = async { firstName() }
        val summary = api.summary(month.toString())
        Dashboard(
            name = profile.await(),
            balance = balance.await(),
            income = summary.incomeCents,
            expense = summary.expenseCents,
            net = summary.netCents,
            categories = summary.byCategory.map {
                CategoryTotal(it.name, it.type == "expense", it.totalCents)
            },
            recent = recent.await().take(5).map {
                RecentMovement(
                    it.id,
                    it.note,
                    it.categoryName,
                    it.categoryIcon,
                    LocalDate.parse(it.date),
                    it.type == "expense",
                    it.amountCents,
                )
            },
        )
    }

    private suspend fun firstName(): String? = try {
        api.profile().name?.trim()?.substringBefore(' ')?.ifBlank { null }
    } catch (_: IOException) {
        null
    } catch (_: HttpException) {
        null
    } catch (_: SerializationException) {
        null
    }
}
