package com.raja.expensetracker.sms

import com.raja.expensetracker.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsParserTest {

    @Test
    fun `parses UPI debit message`() {
        val body = "Rs.500.00 debited from A/c no. XX1234 on 04-07-26 to VPA merchant@ybl " +
            "(UPI Ref No 123456789012).Avl Bal Rs 10,000.00.If not you, SMS BLOCKUPI Cust ID " +
            "to 919951860002-Axis Bank"

        val result = SmsParser.parse(body)

        assertNotNull(result)
        assertEquals(TransactionType.DEBIT, result!!.type)
        assertEquals(50000L, result.amountMinorUnits)
    }

    @Test
    fun `parses card debit message with merchant`() {
        val body = "Rs.1,250.50 spent on your Axis Bank Card XX1234 at AMAZON RETAIL on " +
            "04-07-26. Avl limit Rs 50,000.00 - Axis Bank"

        val result = SmsParser.parse(body)

        assertNotNull(result)
        assertEquals(TransactionType.DEBIT, result!!.type)
        assertEquals(125050L, result.amountMinorUnits)
        assertEquals("AMAZON RETAIL", result.merchant)
    }

    @Test
    fun `parses UPI credit message`() {
        val body = "Rs.2,000.00 credited to your A/c no. XX1234 on 04-07-26 from VPA " +
            "sender@okhdfcbank (UPI Ref No 998877665544). Avl Bal Rs 12,000.00 - Axis Bank"

        val result = SmsParser.parse(body)

        assertNotNull(result)
        assertEquals(TransactionType.CREDIT, result!!.type)
        assertEquals(200000L, result.amountMinorUnits)
    }

    @Test
    fun `parses NEFT credit message using INR prefix`() {
        val body = "INR 15,000.00 credited to A/c No XX1234 on 04-Jul-26 towards NEFT CMS " +
            "number 000123456789. Avl Bal INR 27,000.00-Axis Bank"

        val result = SmsParser.parse(body)

        assertNotNull(result)
        assertEquals(TransactionType.CREDIT, result!!.type)
        assertEquals(1500000L, result.amountMinorUnits)
    }

    @Test
    fun `returns null for OTP message despite containing an amount`() {
        val body = "123456 is the OTP for your Axis Bank transaction of Rs.500. Valid for " +
            "10 mins. Do not share this OTP with anyone - Axis Bank"

        assertNull(SmsParser.parse(body))
    }

    @Test
    fun `returns null for promotional message with no amount`() {
        val body = "Get up to 25% cashback on Axis Bank Credit Card. Visit nearest branch " +
            "or check axisbank.com for details - Axis Bank"

        assertNull(SmsParser.parse(body))
    }

    @Test
    fun `axis sender regex matches common DLT sender id variants`() {
        listOf("AD-AXISBK", "VM-AXISBK-S", "AX-AXISBK", "AxisBank Alerts").forEach { sender ->
            assertTrue("expected match for $sender", SmsParser.AXIS_SENDER_REGEX.containsMatchIn(sender))
        }
    }

    @Test
    fun `axis sender regex does not match unrelated sender`() {
        assertTrue(!SmsParser.AXIS_SENDER_REGEX.containsMatchIn("HDFCBK"))
    }
}
