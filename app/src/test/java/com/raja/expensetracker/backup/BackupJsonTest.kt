package com.raja.expensetracker.backup

import com.raja.expensetracker.data.Category
import com.raja.expensetracker.data.Expense
import com.raja.expensetracker.data.TransactionType
import com.raja.expensetracker.data.backup.BackupJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupJsonTest {

    private val sampleCategories = listOf(
        Category(id = 1, name = "Food & Dining", createdAt = 1_700_000_000_000),
        Category(id = 2, name = "Transport", createdAt = 1_700_000_001_000)
    )

    private val sampleExpenses = listOf(
        Expense(
            id = 1,
            amountMinorUnits = 50000,
            type = TransactionType.DEBIT,
            category = "Food & Dining",
            timestamp = 1_751_600_000_000,
            rawSmsBody = "Rs.500.00 debited...",
            senderAddress = "AD-AXISBK",
            merchant = "Swiggy"
        ),
        Expense(
            id = 2,
            amountMinorUnits = 200000,
            type = TransactionType.CREDIT,
            category = null,
            timestamp = 1_751_600_100_000,
            rawSmsBody = "Rs.2,000.00 credited...",
            senderAddress = "AD-AXISBK",
            merchant = null
        )
    )

    @Test
    fun `export then parseImport round-trips category and expense fields excluding ids`() {
        val json = BackupJson.export(sampleCategories, sampleExpenses).toString()

        val payload = BackupJson.parseImport(json)

        assertEquals(sampleCategories.map { it.name to it.createdAt }, payload.categories.map { it.name to it.createdAt })
        assertEquals(
            sampleExpenses.map {
                listOf(it.amountMinorUnits, it.type, it.category, it.timestamp, it.rawSmsBody, it.senderAddress, it.merchant)
            },
            payload.expenses.map {
                listOf(it.amountMinorUnits, it.type, it.category, it.timestamp, it.rawSmsBody, it.senderAddress, it.merchant)
            }
        )
    }

    @Test
    fun `null category and merchant survive round-trip as null, not empty string`() {
        val json = BackupJson.export(emptyList(), sampleExpenses).toString()

        val payload = BackupJson.parseImport(json)

        assertEquals(null, payload.expenses[1].category)
        assertEquals(null, payload.expenses[1].merchant)
    }

    @Test
    fun `rejects a file with an unsupported version`() {
        val badJson = """{"version":99,"categories":[],"expenses":[]}"""

        assertThrows(IllegalArgumentException::class.java) {
            BackupJson.parseImport(badJson)
        }
    }
}
