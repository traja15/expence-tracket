package com.raja.expensetracker.sms

import com.raja.expensetracker.data.TransactionType

/**
 * Pure-Kotlin, Android-free parser so it can run in fast JVM unit tests.
 * Requiring both an amount match AND a debit/credit verb filters out OTP
 * and promo SMS without needing an explicit blocklist.
 */
object SmsParser {

    val AXIS_SENDER_REGEX = Regex("""(?i)axisbk|axis\s*bank""")

    private val AMOUNT_REGEX = Regex("""(?i)(?:rs\.?|inr)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""")
    private val DEBIT_REGEX = Regex("""(?i)\b(debited|debit|spent|withdrawn|paid)\b""")
    private val CREDIT_REGEX = Regex("""(?i)\b(credited|credit|received|deposited)\b""")
    private val MERCHANT_REGEX = Regex("""(?i)\bat\s+([A-Za-z0-9 &._-]{2,40}?)\s+on\b""")

    fun parse(body: String): ParsedTransaction? {
        val amountMatch = AMOUNT_REGEX.find(body) ?: return null
        val amount = amountMatch.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
        val amountMinorUnits = Math.round(amount * 100)

        val debitPos = DEBIT_REGEX.find(body)?.range?.first ?: Int.MAX_VALUE
        val creditPos = CREDIT_REGEX.find(body)?.range?.first ?: Int.MAX_VALUE
        if (debitPos == Int.MAX_VALUE && creditPos == Int.MAX_VALUE) return null

        val type = if (debitPos <= creditPos) TransactionType.DEBIT else TransactionType.CREDIT
        val merchant = MERCHANT_REGEX.find(body)?.groupValues?.get(1)?.trim()
        return ParsedTransaction(amountMinorUnits, type, merchant)
    }
}
