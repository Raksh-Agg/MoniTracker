/**
 * Verbatim port of Monix tests/parser.test.ts (vitest) to JUnit.
 * Each test keeps the original message bodies and assertions.
 */
package com.monitracker.app.monix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val BASE = 1_760_000_000L // epoch seconds
private const val MIN = 60L

private fun sms(sender: String, body: String, offsetSec: Long = 0): RawSMS =
    RawSMS(sender, body, BASE + offsetSec)

/** Advance the ledger: parse `sms` with `ctx`, push result back into ctx. */
private fun feed(smsRaw: RawSMS, ctx: LedgerContext): ParsedTransaction? {
    val out = MonixParser.parseSMS(smsRaw, ctx)
    if (out != null) ctx.recentTransactions.add(0, out)
    return out
}

class MonixParserTest {

    /* ------------------------------------------------------------------ */
    /* Stage 1 — sender gatekeeper                                         */
    /* ------------------------------------------------------------------ */

    @Test
    fun `accepts a valid DLT header and resolves the institution`() {
        val t = MonixParser.parseSMS(
            sms(
                "AD-HDFCBK",
                "Rs.250.00 spent on your HDFC Bank Debit Card XX1234 on 12/11/26 14:32:05 at SWIGGY_BLR. Avl Bal Rs.10,500.00",
            ),
        )
        assertNotNull(t)
        assertEquals("HDFC Bank", t!!.institution)
    }

    @Test
    fun `accepts lowercase sender ids after normalization`() {
        val t = MonixParser.parseSMS(
            sms("jm-sbiupi", "Rs 1000.00 debited from your A/c XX5678 on 12-11-26 by NEFT-REF NB123456789. -SBI"),
        )
        assertNotNull(t)
        assertEquals("State Bank of India", t!!.institution)
    }

    @Test
    fun `rejects 10-digit mobile-number senders`() {
        val t = MonixParser.parseSMS(sms("9876543210", "Rs.500.00 spent at SWIGGY"))
        assertNull(t)
    }

    @Test
    fun `rejects shortcodes and alpha senders without a DLT prefix`() {
        val t = MonixParser.parseSMS(sms("JIOOFF", "Rs.500.00 spent at SWIGGY. Limited time offer"))
        assertNull(t)
    }

    @Test
    fun `accepts unknown-but-valid 6-char suffixes with institution null (extensible registry)`() {
        val result = MonixParser.parseSMSWithTrace(
            sms("AD-XYZBNK", "Rs.300.00 debited from A/c XX1234 on 12-11-26 towards FRESH MART."),
        )
        assertNotNull(result.transaction)
        assertNull(result.transaction!!.institution)
        assertTrue(result.transaction!!.senderUnknown)
    }

    @Test
    fun `marks registered bank card wallet senders as known`() {
        val t = MonixParser.parseSMS(
            sms("AD-HDFCBK", "Rs.300.00 debited from A/c XX1234 on 12-11-26 towards FRESH MART."),
        )
        assertNotNull(t)
        assertFalse(t!!.senderUnknown)
    }

    /* ------------------------------------------------------------------ */
    /* Stage 2 — noise discarder                                           */
    /* ------------------------------------------------------------------ */

    @Test
    fun `drops OTP messages`() {
        val t = MonixParser.parseSMS(
            sms("AD-HDFCBK", "Dear Customer, 482910 is your OTP for UPI transaction. Do not share. -HDFC Bank"),
        )
        assertNull(t)
    }

    @Test
    fun `drops declined transactions`() {
        val t = MonixParser.parseSMS(
            sms("VK-ICICIB", "Rs.500.00 transaction declined due to insufficient balance in A/c XX1234."),
        )
        assertNull(t)
    }

    @Test
    fun `drops collect requests and money requests`() {
        val t = MonixParser.parseSMS(
            sms("JM-SBIUPI", "VIRAJ@ybl has requested money of Rs.500. Approve collect request in your UPI app."),
        )
        assertNull(t)
    }

    @Test
    fun `drops mandate-created notifications`() {
        val t = MonixParser.parseSMS(
            sms("JM-SBIUPI", "UPI mandate created for Rs.999. Auto debit on 20th monthly."),
        )
        assertNull(t)
    }

    @Test
    fun `drops upcoming EMI reminders`() {
        val t = MonixParser.parseSMS(
            sms("AX-AMEXIN", "Your upcoming EMI of Rs.5,000 will be auto debited on 15-11-26."),
        )
        assertNull(t)
    }

    @Test
    fun `drops credit card statement and total amount due alerts`() {
        val t = MonixParser.parseSMS(
            sms(
                "VK-ICICIB",
                "Your ICICI Card total amount due is Rs.12,345.00, minimum amount due Rs.1,234.00, payment due date 20-11-26.",
            ),
        )
        assertNull(t)
    }

    @Test
    fun `drops promotional loan offers`() {
        val t = MonixParser.parseSMS(
            sms("AD-HDFCBK", "Get pre-approved personal loan up to Rs.5,00,000. Apply now!"),
        )
        assertNull(t)
    }

    @Test
    fun `keeps refund confirmations that mention a failed original transaction`() {
        val t = MonixParser.parseSMS(
            sms(
                "AD-HDFCBK",
                "Refund of Rs.499.00 for failed transaction credited to your HDFC Bank Credit Card XX9876 on 12/11/26. Ref 555544443333",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.REFUND, t!!.type)
    }

    /* ------------------------------------------------------------------ */
    /* Stage 3 — extraction: card swipes                                   */
    /* ------------------------------------------------------------------ */

    @Test
    fun `parses an HDFC debit card swipe`() {
        val t = MonixParser.parseSMS(
            sms(
                "AD-HDFCBK",
                "Dear Customer, Rs.250.00 spent on your HDFC Bank Debit Card XX1234 on 12/11/26 14:32:05 at SWIGGY_BLR. Avl Bal Rs.10,500.00",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(250.0, t.amount, 0.0)
        assertEquals(AccountRef(AccountType.BANK, "1234"), t.account)
        assertEquals(PaymentMode.CARD, t.paymentMode)
        assertEquals("SWIGGY_BLR", t.rawMerchant)
        assertEquals(Category.FOOD_AND_DINING, t.category)
        assertEquals(10500.0, t.availableBalance!!, 0.0)
    }

    @Test
    fun `parses an ICICI credit card swipe`() {
        val t = MonixParser.parseSMS(
            sms(
                "VK-ICICIB",
                "Rs.1,599.00 spent on ICICI Bank Credit Card XX4321 on 12/11/26 at FLIPKART INTERNET. Avl Lmt Rs.45,000.00",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(1599.0, t.amount, 0.0)
        assertEquals(AccountRef(AccountType.CREDIT_CARD, "4321"), t.account)
        assertEquals(Category.SHOPPING, t.category)
    }

    @Test
    fun `parses an SBI debit with Indian-comma amount`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs 1,25,000.50 debited from your A/c XX5678 on 12-11-26 at RELIANCE SMART BAZAAR. Avl Bal Rs.8,000",
            ),
        )
        assertNotNull(t)
        assertEquals(125000.5, t!!.amount, 0.0)
        assertEquals(AccountRef(AccountType.BANK, "5678"), t.account)
        assertEquals(Category.GROCERIES, t.category)
    }

    @Test
    fun `parses an Axis credit card entertainment spend`() {
        val t = MonixParser.parseSMS(
            sms(
                "AX-AXISBN",
                "Rs.899.00 spent on Axis Bank Credit Card XX4455 on 12/11/26 at NETFLIX.COM. Avl Lmt Rs.95,000",
            ),
        )
        assertNotNull(t)
        assertEquals(AccountRef(AccountType.CREDIT_CARD, "4455"), t!!.account)
        assertEquals(Category.ENTERTAINMENT, t.category)
    }

    @Test
    fun `parses a Kotak debit card grocery swipe`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-KOTAKB",
                "Thank you for using your Kotak Debit Card XX7788 for Rs.320.00 at BLINKIT on 12-11-26. Avl Bal Rs.5,200",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(AccountRef(AccountType.BANK, "7788"), t.account)
        assertEquals(Category.GROCERIES, t.category)
    }

    @Test
    fun `parses an AMEX card via Card ending format`() {
        val t = MonixParser.parseSMS(
            sms(
                "AX-AMEXIN",
                "INR 1,250.00 charged to your American Express Card ending 1005 on 12/11/26 at AMAZON.IN.",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(1250.0, t.amount, 0.0)
        assertEquals(AccountRef(AccountType.CREDIT_CARD, "1005"), t.account)
        assertEquals(Category.SHOPPING, t.category)
    }

    /* ------------------------------------------------------------------ */
    /* Stage 3 — extraction: UPI / wallet / gateway                        */
    /* ------------------------------------------------------------------ */

    @Test
    fun `parses a GPay PhonePe-style UPI P2M debit with VPA`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.450 debited from A/c XX1234 to SWIGGY@ybl on 12-11-26 via UPI. Ref 402912345678",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(PaymentMode.UPI, t.paymentMode)
        assertEquals("swiggy@ybl", t.upiVpa)
        assertEquals("402912345678", t.referenceId)
        assertEquals(Category.FOOD_AND_DINING, t.category)
    }

    @Test
    fun `parses a P2P UPI transfer to a person as Transfers`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.500 debited from A/c XX1234 to VIRAJ_SHARMA@ybl on 12-11-26. Ref 409876543210",
            ),
        )
        assertNotNull(t)
        assertEquals(PaymentMode.UPI, t!!.paymentMode)
        assertEquals(Category.TRANSFERS, t.category)
    }

    @Test
    fun `parses a Paytm UPI transaction (made a UPI transaction)`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-PAYTMS",
                "You have made a UPI transaction of Rs.99.00 to ZOMATO@paytm on 12/11/26. Ref 412345678901",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(99.0, t.amount, 0.0)
        assertEquals(PaymentMode.UPI, t.paymentMode)
        assertEquals(Category.FOOD_AND_DINING, t.category)
    }

    @Test
    fun `parses an incoming UPI credit from a person`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.1000 credited to A/c XX1234 from RAMESH_K@okaxis on 12-11-26. Ref 411122233344",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.CREDIT, t!!.type)
        assertEquals(PaymentMode.UPI, t.paymentMode)
        assertEquals(Category.TRANSFERS, t.category)
    }

    @Test
    fun `categorizes IRCTC as Trips`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.1,250 debited from A/c XX1234 to IRCTC@payu on 12-11-26. Ref 408887776655",
            ),
        )
        assertNotNull(t)
        assertEquals(Category.TRIPS, t!!.category)
    }

    @Test
    fun `categorizes Dream11 as Sports`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.500 debited from A/c XX1234 to DREAM11@hdfcbank on 12-11-26. Ref 407776665544",
            ),
        )
        assertNotNull(t)
        assertEquals(Category.SPORTS, t!!.category)
    }

    @Test
    fun `strips the RAZORPAY gateway prefix`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.1299 debited from A/c XX1234 towards RAZORPAY*FLIPKART via UPI on 12/11/26. Ref 405555666777",
            ),
        )
        assertNotNull(t)
        assertEquals("RAZORPAY*FLIPKART", t!!.rawMerchant)
        assertEquals("Flipkart", t.merchantName)
        assertEquals(Category.SHOPPING, t.category)
    }

    @Test
    fun `strips the PAYU gateway prefix`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.749 debited from A/c XX1234 towards PAYU*ZOMATO on 12/11/26 via UPI. Ref 403333444455",
            ),
        )
        assertNotNull(t)
        assertEquals("Zomato", t!!.merchantName)
        assertEquals(Category.FOOD_AND_DINING, t.category)
    }

    @Test
    fun `strips the BILLDESK gateway prefix (utility bill)`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.1,180.00 debited from A/c XX1234 towards BILLDESK*BESCOM on 12-11-26 via UPI. Ref NB555123456",
            ),
        )
        assertNotNull(t)
        assertEquals("Bescom", t!!.merchantName)
        assertEquals(Category.BILLS_AND_UTILITIES, t.category)
        assertEquals("NB555123456", t.referenceId)
    }

    @Test
    fun `parses a Paytm Wallet debit`() {
        val t = MonixParser.parseSMS(
            sms("AD-PAYTMP", "Paytm: Rs.100 debited from your Paytm Wallet to ZOMATO. Order #12345"),
        )
        assertNotNull(t)
        assertEquals(AccountRef(AccountType.WALLET, ""), t!!.account)
        assertEquals(Category.FOOD_AND_DINING, t.category)
    }

    @Test
    fun `parses an IRCTC booking via the info merchant pattern`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.1,450.00 debited from A/c XX1234 on 12-11-26 info: IRCTC via UPI. Ref 407778889990",
            ),
        )
        assertNotNull(t)
        assertEquals(Category.TRIPS, t!!.category)
    }

    @Test
    fun `parses an ATM cash withdrawal`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.2,000.00 withdrawn at ATM SBI XX1234 on 12-11-26. Avl Bal Rs.8,000",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.DEBIT, t!!.type)
        assertEquals(PaymentMode.ATM, t.paymentMode)
        assertEquals(AccountRef(AccountType.BANK, "1234"), t.account)
        assertEquals(Category.TRANSFERS, t.category)
    }

    @Test
    fun `parses a NEFT salary credit with non-12-digit bank reference`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "INR 1200.00 credited to your A/c XX5678 on 12-11-26 by NEFT-REF NB123456789. -SBI",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.CREDIT, t!!.type)
        assertEquals(PaymentMode.NEFT, t.paymentMode)
        assertEquals("NB123456789", t.referenceId)
        assertNull(t.rawMerchant)
        assertEquals(Category.UNCATEGORIZED, t.category)
    }

    @Test
    fun `parses cashback credited to a wallet`() {
        val t = MonixParser.parseSMS(
            sms("AD-PAYTMP", "Rs.50 cashback credited to your Paytm Wallet on 12-11-26. Ref 881234567890"),
        )
        assertNotNull(t)
        assertEquals(TxnType.CREDIT, t!!.type)
        assertEquals(AccountRef(AccountType.WALLET, ""), t.account)
    }

    /* ------------------------------------------------------------------ */
    /* Stage 4 — reconciliation                                            */
    /* ------------------------------------------------------------------ */

    @Test
    fun `flags both legs of a self-transfer within 10 minutes`() {
        val ctx = LedgerContext()
        val debit = feed(
            sms(
                "AD-HDFCBK",
                "Amount Rs.35,000.00 transferred from A/c XX1234 to A/c XX5678 (ICICI) on 12-11-26. Ref IMPS987654321012",
                0,
            ),
            ctx,
        )
        assertNotNull(debit)
        assertEquals(TxnType.TRANSFER, debit!!.type)

        val credit = feed(
            sms(
                "VK-ICICIB",
                "Rs.35,000.00 credited to A/c XX5678 from A/c XX1234 on 12-11-26. Ref IMPS987654321012",
                5 * MIN,
            ),
            ctx,
        )
        assertNotNull(credit)
        assertEquals(TxnType.CREDIT, credit!!.type)
        assertTrue(credit.isSelfTransfer)
        // The previously stored debit leg was flipped in place.
        assertTrue(ctx.recentTransactions.first { it.id == debit.id }.isSelfTransfer)
        assertEquals(Category.TRANSFERS, credit.category)
    }

    @Test
    fun `keeps dual alerts that share an RRN but use different wording`() {
        val ctx = LedgerContext()
        val first = feed(
            sms(
                "AD-HDFCBK",
                "Rs.450.00 debited from A/c XX1234 on 12-11-26 towards SWIGGY via UPI. Ref 402912345678",
                0,
            ),
            ctx,
        )
        assertNotNull(first)

        // Same transaction re-alerted by the UPI app — different message text, so
        // under the exact-duplicate rule this is kept as its own ledger entry.
        val dup = feed(
            sms(
                "JM-PAYTMS",
                "You have made a UPI payment of Rs.450.00 to SWIGGY@ybl. Ref 402912345678",
                MIN,
            ),
            ctx,
        )
        assertNotNull(dup)
    }

    @Test
    fun `drops an exact re-send identical message body at the identical timestamp`() {
        val ctx = LedgerContext()
        val body = "Rs.450.00 debited from A/c XX1234 on 12-11-26 towards SWIGGY via UPI. Ref 402912345678"
        val first = feed(sms("AD-HDFCBK", body, 0), ctx)
        assertNotNull(first)

        val resend = feed(sms("AD-HDFCBK", body, 0), ctx)
        assertNull(resend)
    }

    @Test
    fun `keeps an identical body sent a minute later (same message different time)`() {
        val ctx = LedgerContext()
        val body = "Rs.99.00 debited from A/c XX1234 on 12-11-26 towards CHAI POINT via UPI. Ref 401111111111"
        val a = feed(sms("AD-HDFCBK", body, 0), ctx)
        val b = feed(sms("AD-HDFCBK", body, MIN), ctx)
        assertNotNull(a)
        assertNotNull(b)
    }

    @Test
    fun `keeps same-amount debits on different accounts even minutes apart`() {
        val ctx = LedgerContext()
        val a = feed(
            sms("AD-HDFCBK", "Rs.500.00 debited from A/c XX1234 on 12-11-26 towards RENT.", 0),
            ctx,
        )
        assertNotNull(a)

        val b = feed(
            sms("VK-ICICIB", "Rs.500.00 debited from A/c XX5678 on 12-11-26 towards RENT.", MIN),
            ctx,
        )
        assertNotNull(b)
    }

    @Test
    fun `keeps the same amount on the same account when outside the 2-minute window`() {
        val ctx = LedgerContext()
        val a = feed(
            sms(
                "JM-SBIUPI",
                "Rs.99.00 debited from A/c XX1234 on 12-11-26 towards CHAI POINT via UPI. Ref 401111111111",
                0,
            ),
            ctx,
        )
        val b = feed(
            sms(
                "JM-SBIUPI",
                "Rs.99.00 debited from A/c XX1234 on 12-11-26 towards CHAI POINT via UPI. Ref 402222222222",
                5 * MIN,
            ),
            ctx,
        )
        assertNotNull(a)
        assertNotNull(b)
    }

    @Test
    fun `pairs self-transfer legs by shared RRN even far apart in time`() {
        val ctx = LedgerContext()
        val debit = feed(
            sms(
                "AD-HDFCBK",
                "Rs.10,000.00 debited from A/c XX1234 on 12-11-26. Ref 412345678901",
                0,
            ),
            ctx,
        )
        assertNotNull(debit)

        val credit = feed(
            sms(
                "JM-SBIUPI",
                "Rs.10,000.00 credited to A/c XX5678 on 12-11-26. Ref 412345678901",
                30 * MIN,
            ),
            ctx,
        )
        assertNotNull(credit)
        assertTrue(credit!!.isSelfTransfer)
    }

    /* ------------------------------------------------------------------ */
    /* Stage 5 — categorizer                                               */
    /* ------------------------------------------------------------------ */

    @Test
    fun `honours user override rules above the dictionary`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.200 debited from A/c XX1234 to LANDLORD_SHARMA@okaxis on 12-11-26. Ref 409998888777",
            ),
            LedgerContext(
                userRules = listOf(
                    UserRule("LANDLORD_SHARMA", Category.BILLS_AND_UTILITIES),
                ),
            ),
        )
        assertNotNull(t)
        assertEquals(Category.BILLS_AND_UTILITIES, t!!.category)
    }

    @Test
    fun `honours user override rules matching on VPA`() {
        val t = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.200 debited from A/c XX1234 to flat.rent@icici on 12-11-26. Ref 409998888776",
            ),
            LedgerContext(
                userRules = listOf(
                    UserRule("flat.rent@icici", Category.BILLS_AND_UTILITIES),
                ),
            ),
        )
        assertNotNull(t)
        assertEquals(Category.BILLS_AND_UTILITIES, t!!.category)
    }

    @Test
    fun `categorizes known brands from the dictionary`() {
        val cases = listOf(
            Triple(
                "JM-SBIUPI",
                "Rs.300 debited from A/c XX1234 to ZERODHA on 12-11-26. Ref 407771111222",
                Category.INVESTMENTS_AND_EMI,
            ),
            Triple(
                "AD-HDFCBK",
                "Rs.600 debited from A/c XX1234 towards AIRTEL PREPAID on 12-11-26. Ref 407771111223",
                Category.BILLS_AND_UTILITIES,
            ),
            Triple(
                "AD-HDFCBK",
                "Rs.450 debited from A/c XX1234 on 12-11-26 at UBER INDIA. Ref 407771111224",
                Category.TRANSPORT_AND_FUEL,
            ),
        )
        for ((sender, body, expected) in cases) {
            val t = MonixParser.parseSMS(sms(sender, body))
            assertNotNull(body, t)
            assertEquals(expected, t!!.category)
        }
    }

    @Test
    fun `treats uncategorized card spend without merchant as Uncategorized`() {
        val t = MonixParser.parseSMS(
            sms("AD-HDFCBK", "Rs.499.00 spent on your HDFC Bank Debit Card XX1234 on 12/11/26."),
        )
        assertNotNull(t)
        assertEquals(Category.UNCATEGORIZED, t!!.category)
    }

    @Test
    fun `sender trust gate - still parses unknown senders but flags them`() {
        val t = MonixParser.parseSMS(
            sms(
                "AD-ZOMATO-S",
                "Rs.500.00 debited from A/c XX1234 on 12-11-26 towards ZOMATO ORDER. Ref 402912345678",
            ),
        )
        assertNotNull(t)
        assertTrue(t!!.senderUnknown)
    }

    @Test
    fun `sender trust gate - marks registered bank card wallet senders as trusted`() {
        val t = MonixParser.parseSMS(
            sms(
                "AD-HDFCBK",
                "Rs.250.00 spent on your HDFC Bank Debit Card XX1234 on 12/11/26 14:32:05 at SWIGGY_BLR. Avl Bal Rs.10,500.00",
            ),
        )
        assertNotNull(t)
        assertFalse(t!!.senderUnknown)
    }

    /* ------------------------------------------------------------------ */
    /* Refund / reversal handling                                          */
    /* ------------------------------------------------------------------ */

    @Test
    fun `drops refund promises (money not moved yet) even from trusted senders`() {
        val initiated = MonixParser.parseSMS(
            sms(
                "AD-HDFCBK",
                "Refund of Rs. 326.39 for your order from Californi a Burrito has been initiated and will be credited by Sep 17, 2026",
            ),
        )
        val promised = MonixParser.parseSMS(
            sms(
                "VK-ICICIB",
                "Refund of Rs. 326.39 for your order from Cailforni a Burrito has been successfully process and shall reflect in your account by now",
            ),
        )
        assertNull(initiated)
        assertNull(promised)
    }

    @Test
    fun `keeps bank refund confirmations asserting the money landed`() {
        val t = MonixParser.parseSMS(
            sms(
                "AD-HDFCBK",
                "Refund of Rs.499.00 for failed transaction credited to your HDFC Bank Credit Card XX9876 on 12/11/26. Ref 555544443333",
            ),
        )
        assertNotNull(t)
        assertEquals(TxnType.REFUND, t!!.type)
    }

    @Test
    fun `pairs a wallet reversal with the original spend and flags both`() {
        val ctx = LedgerContext()
        val spend = feed(
            sms(
                "BP-Pluxee-S",
                "Rs. 326.39 spent from Pluxee Meal wallet, card no.xx4502 on 14-09-2026 16:47:38 at ETERNAL LIM. Avl bal Rs.24674.64. Not you call 18002106919",
                0,
            ),
            ctx,
        )
        assertNotNull(spend)
        assertEquals(TxnType.DEBIT, spend!!.type)
        assertFalse(spend.isReversed)

        val reversal = feed(
            sms(
                "BP-Pluxee-S",
                "Your Pluxee Card xx4502 has been credited with INR 326.39 on Mon Sep 14 2026 17:14:26as a reversal against a previous transaction on Sep 14,2026 16:46:38",
                27 * MIN,
            ),
            ctx,
        )
        assertNotNull(reversal)
        assertEquals(TxnType.REFUND, reversal!!.type)
        assertEquals(spend.id, reversal.reversesTxnId)
        // The original spend was flipped in place.
        assertTrue(spend.isReversed)
        assertTrue(ctx.recentTransactions.first { it.id == spend.id }.isReversed)
    }

    /* ------------------------------------------------------------------ */
    /* public API                                                          */
    /* ------------------------------------------------------------------ */

    @Test
    fun `produces deterministic ids for identical payloads`() {
        val body = "Rs.450 debited from A/c XX1234 to SWIGGY@ybl on 12-11-26 via UPI. Ref 402912345678"
        val a = MonixParser.parseSMS(sms("JM-SBIUPI", body, 0))
        val b = MonixParser.parseSMS(sms("JM-SBIUPI", body, 0))
        assertEquals(a!!.id, b!!.id)
    }

    @Test
    fun `normalizes seconds-based timestamps to milliseconds`() {
        assertEquals(1_760_000_000_000L, MonixParser.normalizeTimestamp(1_760_000_000L))
        val t = MonixParser.parseSMS(
            sms("JM-SBIUPI", "Rs.100 debited from A/c XX1234 on 12-11-26 via UPI. Ref 405555000001"),
        )
        assertEquals(1_760_000_000_000L, t!!.timestamp)
    }

    @Test
    fun `returns a confidence score reflecting field coverage`() {
        val rich = MonixParser.parseSMS(
            sms(
                "JM-SBIUPI",
                "Rs.450 debited from A/c XX1234 to SWIGGY@ybl on 12-11-26 via UPI. Ref 402912345678",
            ),
        )
        val poor = MonixParser.parseSMS(
            sms("AD-HDFCBK", "Rs.499.00 spent on your HDFC Bank Debit Card XX1234 on 12/11/26."),
        )
        assertTrue(rich!!.confidence > poor!!.confidence)
        assertTrue(rich.confidence <= 1.0)
    }
}
