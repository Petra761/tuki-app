package bo.tuki.app.feature.home.data

import bo.tuki.app.feature.home.domain.CategoryTotal
import bo.tuki.app.feature.home.domain.Dashboard
import bo.tuki.app.feature.home.domain.money
import java.time.YearMonth
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeTest {
    private val empty = Dashboard(null, 0, 0, 0, 0, emptyList(), emptyList())

    @Test
    fun emptyMonthHasNoRatioOrSlices() {
        assertNull(empty.spentPercent)
        assertTrue(empty.distribution(true).isEmpty())
    }

    @Test
    fun overspendingCanExceedOneHundredPercent() {
        assertEquals(125, empty.copy(income = 400, expense = 500).spentPercent)
    }

    @Test
    fun formatUsesCentsAndBolivianSeparators() {
        assertEquals("Bs 4.486,25", money(448625))
        assertEquals("−Bs 0,01", money(-1))
        assertEquals("+Bs 0,05", money(-5, true))
    }

    @Test
    fun chartSeparatesTypesAndExcludesRefundsFromAngles() {
        val rows = listOf(
            CategoryTotal("A", true, 100),
            CategoryTotal("B", false, 800),
            CategoryTotal("C", true, 300),
            CategoryTotal("D", true, -20),
        )
        val data = empty.copy(categories = rows)
        assertEquals(listOf(75, 25, 0), data.distribution(true).map { it.percent })
        assertEquals("C", data.distribution(true).first().category.name)
        assertEquals(100, data.distribution(false).single().percent)
    }

    @Test
    fun refundOnlyHasNoInvalidAngles() {
        val rows = listOf(CategoryTotal("A", true, -100))
        assertEquals(0.0, empty.copy(categories = rows).distribution(true).single().fraction, 0.0)
    }

    @Test
    fun usesServerBalanceAndRequestsFiveRecentMovements() = runBlocking {
        val api = object : HomeApi {
            override suspend fun profile() = ProfileDto("Ivar Ignacio")

            override suspend fun balance() = BalanceDto(-12345)

            override suspend fun summary(month: String): MonthDto {
                assertEquals("2026-01", month)
                return MonthDto(200, 100, 100, emptyList())
            }

            override suspend fun recent(limit: Int): RecentDto {
                assertEquals(5, limit)
                val row = EntryDto("m1", null, "Casa", "home", "2026-01-01", "expense", -40)
                return RecentDto(List(6) { row })
            }
        }
        val result = RemoteHome(api).load(YearMonth.of(2026, 1))
        assertEquals(-12345L, result.balance)
        assertEquals(5, result.recent.size)
        assertTrue(result.recent.first().credit)
        assertEquals("Ivar", result.name)
    }
}
