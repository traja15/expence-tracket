package com.raja.expensetracker.data.backup

import com.raja.expensetracker.data.Category
import com.raja.expensetracker.data.Expense
import com.raja.expensetracker.data.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class ImportPayload(val categories: List<Category>, val expenses: List<Expense>)

/**
 * Ids are deliberately omitted on both entities: both are Room autoGenerate
 * primary keys, meaningless across an install boundary, and get fresh ids
 * on import.
 */
object BackupJson {
    const val CURRENT_VERSION = 1

    fun export(categories: List<Category>, expenses: List<Expense>): JSONObject {
        val categoriesJson = JSONArray()
        categories.forEach { category ->
            categoriesJson.put(
                JSONObject().apply {
                    put("name", category.name)
                    put("createdAt", category.createdAt)
                }
            )
        }

        val expensesJson = JSONArray()
        expenses.forEach { expense ->
            expensesJson.put(
                JSONObject().apply {
                    put("amountMinorUnits", expense.amountMinorUnits)
                    put("type", expense.type.name)
                    put("category", expense.category ?: JSONObject.NULL)
                    put("timestamp", expense.timestamp)
                    put("rawSmsBody", expense.rawSmsBody)
                    put("senderAddress", expense.senderAddress)
                    put("merchant", expense.merchant ?: JSONObject.NULL)
                }
            )
        }

        return JSONObject().apply {
            put("version", CURRENT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("categories", categoriesJson)
            put("expenses", expensesJson)
        }
    }

    fun parseImport(json: String): ImportPayload {
        val root = JSONObject(json)
        val version = root.optInt("version", -1)
        require(version == CURRENT_VERSION) {
            "Unsupported backup file version: $version (expected $CURRENT_VERSION)"
        }

        val categoriesJson = root.getJSONArray("categories")
        val categories = (0 until categoriesJson.length()).map { index ->
            val obj = categoriesJson.getJSONObject(index)
            Category(name = obj.getString("name"), createdAt = obj.getLong("createdAt"))
        }

        val expensesJson = root.getJSONArray("expenses")
        val expenses = (0 until expensesJson.length()).map { index ->
            val obj = expensesJson.getJSONObject(index)
            Expense(
                amountMinorUnits = obj.getLong("amountMinorUnits"),
                type = TransactionType.valueOf(obj.getString("type")),
                category = if (obj.isNull("category")) null else obj.getString("category"),
                timestamp = obj.getLong("timestamp"),
                rawSmsBody = obj.getString("rawSmsBody"),
                senderAddress = obj.getString("senderAddress"),
                merchant = if (obj.isNull("merchant")) null else obj.getString("merchant")
            )
        }

        return ImportPayload(categories, expenses)
    }
}
