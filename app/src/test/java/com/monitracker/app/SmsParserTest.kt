package com.monitracker.app

import com.monitracker.app.data.sms.samplePaymentSms
import com.monitracker.app.data.sms.SmsParser
import com.monitracker.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the sample bank/UPI SMS from [SampleSmsKt] all parse into
 * sensible transactions - these are the formats the scanner relies on.
 */
class SmsParserTest {

    private val parser = SmsParser()

    @Test
    fun `all sample SMS parse into a transaction`() {
        val failures = samplePaymentSms.mapIndexed { i, body -> i to parser.parse(body) }
            .filter { (_, parsed) -> parsed == null }
            .map { (i, _) -> "sample[$i]: ${samplePaymentSms[i]}" }

        assertTrue("Samples failed to parse: $failures", failures.isEmpty())
    }

    @Test
    fun `sample amounts are extracted correctly`() {
        val expected = listOf(
            1250.00, // Swiggy debit
            599.00,  // Netflix card spend
            25000.00, // Salary credit
            250.00,  // UPI payment
            99.00,   // Netflix subscription
            450.00,  // Amazon Pay
            500.00,  // UPI credit
            1299.00, // Flipkart
            300.00,  // ATM withdrawal
            1145.00, // Electricity bill
            239.00,  // Recharge
            180.00   // Ola ride
        )

        samplePaymentSms.forEachIndexed { i, body ->
            val parsed = parser.parse(body)
            assertNotNull("sample[$i] did not parse", parsed)
            assertEquals("sample[$i] amount", expected[i], parsed!!.amount, 0.01)
        }
    }

    @Test
    fun `debit and credit classification`() {
        val debitSamples = listOf(0, 1, 3, 4, 5, 7, 8, 9, 10, 11)
        val creditSamples = listOf(2, 6)

        debitSamples.forEach { i ->
            assertEquals(
                "sample[$i] should be DEBIT",
                TransactionType.DEBIT,
                parser.parse(samplePaymentSms[i])?.type
            )
        }
        creditSamples.forEach { i ->
            assertEquals(
                "sample[$i] should be CREDIT",
                TransactionType.CREDIT,
                parser.parse(samplePaymentSms[i])?.type
            )
        }
    }

    @Test
    fun `known vendors are detected`() {
        assertEquals("Swiggy", parser.parse(samplePaymentSms[0])?.vendor)
        assertEquals("Netflix", parser.parse(samplePaymentSms[1])?.vendor)
        assertEquals("Zomato", parser.parse(samplePaymentSms[3])?.vendor)
        assertEquals("Netflix", parser.parse(samplePaymentSms[4])?.vendor)
        assertEquals("Flipkart", parser.parse(samplePaymentSms[7])?.vendor)
        assertEquals("Ola", parser.parse(samplePaymentSms[11])?.vendor)
    }

    @Test
    fun `balance numbers are not used when a real amount exists`() {
        // The "Avl Bal Rs. 8,500.00" at the end must not win over Rs. 300.00
        val parsed = parser.parse(samplePaymentSms[8])
        assertEquals(300.0, parsed?.amount ?: 0.0, 0.01)
    }

    @Test
    fun `body date is parsed into timestamp`() {
        // "14-11-2026" -> 14 Nov 2026, start of day (no time in SMS)
        val parsed = parser.parse(samplePaymentSms[0])
        val expected = java.util.Calendar.getInstance(java.util.Locale.ENGLISH).apply {
            clear()
            set(2026, java.util.Calendar.NOVEMBER, 14)
        }.timeInMillis
        assertEquals(expected, parsed?.timestamp)
    }

    @Test
    fun `timestamp is null when body has no date`() {
        val parsed = parser.parse("Rs. 500 debited from your account. Call 18001234 for help")
        assertNotNull(parsed)
        assertNull(parsed?.timestamp)
    }

    @Test
    fun `invalid dates do not crash parsing`() {
        // This used to throw inside the two-digit-year handling
        val parsed = parser.parse("Rs. 250 debited from a/c on 14-11-2026 towards Swiggy")
        assertNotNull(parsed)
    }

    @Test
    fun `body time is parsed when present`() {
        val parsed = parser.parse(
            "ICICI Bank Acct XX666 debited for Rs 235.00 on 14-Nov-26,21:45:07;" +
                " Vinay Pratap Si credited. UPI:220503854510"
        )
        assertNotNull(parsed)
        val cal = java.util.Calendar.getInstance(java.util.Locale.ENGLISH).apply {
            clear()
            set(2026, java.util.Calendar.NOVEMBER, 14, 21, 45, 7)
        }
        assertEquals(cal.timeInMillis, parsed?.timestamp)
    }

    @Test
    fun `payee name from message is used as vendor`() {
        val parsed = parser.parse(
            "ICICI Bank Acct XX666 debited for Rs 235.00 on 14-Nov-26;" +
                " Vinay Pratap Si credited. UPI:220503854510. Call 18002662 for dispute."
        )
        assertEquals("Vinay Pratap Si", parsed?.vendor)
    }

    @Test
    fun `sending bank name is never used as vendor`() {
        val parsed = parser.parse(
            "ICICI Bank Acct XX666 debited for Rs 235.00 on 14-Nov-26. " +
                "UPI Ref 220503854510. Call 18002662 for dispute."
        )
        assertNotNull(parsed)
        assertTrue("vendor=${parsed?.vendor}", parsed?.vendor != "Bank")
    }

    @Test
    fun `PM times are converted correctly`() {
        val parsed = parser.parse("Rs. 100 debited on 14/11/2026 09:41 PM")
        val cal = java.util.Calendar.getInstance(java.util.Locale.ENGLISH).apply {
            clear()
            set(2026, java.util.Calendar.NOVEMBER, 14, 21, 41, 0)
        }
        assertEquals(cal.timeInMillis, parsed?.timestamp)
    }
}
