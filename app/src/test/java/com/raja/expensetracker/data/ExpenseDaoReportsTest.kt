package com.raja.expensetracker.data

import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

/**
 * Note: exact day/hour boundary behavior of SQLite's 'localtime' modifier
 * under Robolectric's native SQLite backing may not track a JVM
 * TimeZone.setDefault() call the same way it does on a real device (it can
 * read the host/C-runtime timezone instead). Timestamps here are placed
 * comfortably mid-month/mid-year to avoid asserting on that boundary edge
 * case in an automated test; the plan's manual on-device verification step
 * covers year/month-boundary correctness for real IST behavior.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExpenseDaoReportsTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ExpenseDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.expenseDao()
    }

    private fun millisFor(year: Int, month: Int, day: Int): Long {
        val calendar = Calendar.getInstance(TimeZone.getDefault())
        calendar.set(year, month - 1, day, 12, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun expense(year: Int, month: Int, day: Int, type: TransactionType, amount: Long) = Expense(
        amountMinorUnits = amount,
        type = type,
        category = null,
        timestamp = millisFor(year, month, day),
        rawSmsBody = "test",
        senderAddress = "AD-AXISBK"
    )

    @Test
    fun `getDistinctYears returns years present in data, most recent first`() = runBlocking {
        dao.insert(expense(2024, 6, 15, TransactionType.DEBIT, 1000))
        dao.insert(expense(2025, 3, 10, TransactionType.DEBIT, 2000))
        dao.insert(expense(2025, 9, 1, TransactionType.CREDIT, 3000))

        val years = dao.getDistinctYears().first()

        assertEquals(listOf(2025, 2024), years)
    }

    @Test
    fun `getMonthlyTotalsForYear buckets debit and credit sums per month`() = runBlocking {
        dao.insert(expense(2025, 6, 5, TransactionType.DEBIT, 1000))
        dao.insert(expense(2025, 6, 20, TransactionType.DEBIT, 500))
        dao.insert(expense(2025, 6, 22, TransactionType.CREDIT, 2000))
        dao.insert(expense(2025, 8, 1, TransactionType.DEBIT, 700))
        dao.insert(expense(2024, 6, 1, TransactionType.DEBIT, 99999)) // different year, excluded

        val totals = dao.getMonthlyTotalsForYear("2025").first()

        assertEquals(2, totals.size)
        val june = totals.first { it.month == 6 }
        assertEquals(1500L, june.debitMinorUnits)
        assertEquals(2000L, june.creditMinorUnits)
        val august = totals.first { it.month == 8 }
        assertEquals(700L, august.debitMinorUnits)
        assertEquals(0L, august.creditMinorUnits)
    }

    @Test
    fun `getDebitSpendByCategoryForPeriod filters by year and optional month`() = runBlocking {
        val janFood = expense(2025, 1, 10, TransactionType.DEBIT, 1000).copy(category = "Food")
        val janTransport = expense(2025, 1, 12, TransactionType.DEBIT, 500).copy(category = "Transport")
        val febFood = expense(2025, 2, 5, TransactionType.DEBIT, 300).copy(category = "Food")
        dao.insert(janFood)
        dao.insert(janTransport)
        dao.insert(febFood)

        val wholeYear = dao.getDebitSpendByCategoryForPeriod("2025", null).first()
        assertEquals(2, wholeYear.size)
        assertEquals(1300L, wholeYear.first { it.category == "Food" }.totalAmountMinorUnits)
        assertEquals(500L, wholeYear.first { it.category == "Transport" }.totalAmountMinorUnits)

        val januaryOnly = dao.getDebitSpendByCategoryForPeriod("2025", "01").first()
        assertEquals(2, januaryOnly.size)
        assertEquals(1000L, januaryOnly.first { it.category == "Food" }.totalAmountMinorUnits)
    }

    @Test
    fun `deleteByIds removes only the specified expenses`() = runBlocking {
        val id1 = dao.insert(expense(2025, 1, 1, TransactionType.DEBIT, 100))
        val id2 = dao.insert(expense(2025, 1, 2, TransactionType.DEBIT, 200))
        dao.insert(expense(2025, 1, 3, TransactionType.DEBIT, 300))

        dao.deleteByIds(listOf(id1, id2))

        val remaining = dao.getAllExpenses().first()
        assertEquals(1, remaining.size)
        assertEquals(300L, remaining.first().amountMinorUnits)
    }
}
