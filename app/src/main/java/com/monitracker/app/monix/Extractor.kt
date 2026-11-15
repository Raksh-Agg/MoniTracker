/**
 * Stage 3 — Template-Driven Regex Extraction Engine.
 * Verbatim Kotlin port of src/parser/extractor.ts.
 *
 * Field-level templates are applied in priority order to the message body.
 * Before scanning, the available-balance segment is masked out so it can never
 * be mistaken for the transaction amount or merchant.
 *
 * Minimum viable match = amount + type. Anything missing stays null and is
 * reflected in the confidence score (computed in MonixParser.kt).
 */
package com.monitracker.app.monix

import com.monitracker.app.monix.SenderFilter.SenderInfo

object Extractor {

    /* ------------------------------------------------------------------ */
    /* Amount                                                              */
    /* ------------------------------------------------------------------ */

    /** Matches Rs / Rs. / INR / ₹ followed by an Indian-grouped number (1,25,000.50). */
    private val AMOUNT_RE = Regex("""(?:₹|rs\.?|inr)\s{0,3}(\d[\d,]*(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE)

    /** Balance phrases that must be masked before amount/merchant scanning. */
    private val BALANCE_PHRASE_RE = Regex(
        """\b(?:avl\s*bal(?:ance)?|available\s*bal(?:ance)?|available\s*limit|avl\s*lmt|total\s*bal(?:ance)?|bal(?:ance)?\s*(?:is|:))\b[^\d]{0,15}(?:rs\.?|inr|₹)?\s*\d[\d,]*(?:\.\d{1,2})?""",
        RegexOption.IGNORE_CASE,
    )

    fun parseAmountString(s: String): Double {
        val d = s.replace(",", "").toDoubleOrNull() ?: return Double.NaN
        return Math.round(d * 100) / 100.0
    }

    fun extractBalance(body: String): Double? {
        val m = BALANCE_PHRASE_RE.find(body) ?: return null
        val num = Regex("""(\d[\d,]*(?:\.\d{1,2})?)""").find(m.value) ?: return null
        return parseAmountString(num.groupValues[1])
    }

    /** Replace the balance segment so later scans ignore it. */
    fun maskBalance(body: String): String = BALANCE_PHRASE_RE.replace(body, " AVLBAL ")

    fun extractAmount(masked: String): Double? {
        val m = AMOUNT_RE.find(masked) ?: return null
        return parseAmountString(m.groupValues[1])
    }

    /* ------------------------------------------------------------------ */
    /* Type                                                                */
    /* ------------------------------------------------------------------ */

    fun extractType(body: String): TxnType? {
        if (Regex("""\b(?:refund|reversal)""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return TxnType.REFUND
        if (Regex("""\b(?:debited?|spent|withdrawn|charged|deduct(?:ed|s|ion)?|purchas(?:e|ed|ing)|paid|us(?:e|ed|ing))\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return TxnType.DEBIT
        // HDFC card format: "Txn Rs.X ... At <merchant> ... by UPI <ref>"
        if (Regex("""\btxn\b[\s\S]{0,120}?\b(?:at|to)\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return TxnType.DEBIT
        if (Regex("""\b(?:made|did|initiated)\b[^.]{0,40}?\b(?:transaction|payment)\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return TxnType.DEBIT
        if (Regex("""\b(?:credited?|received|deposited|added\s+to|cashback)\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return TxnType.CREDIT
        if (Regex("""\btransferr?(?:ed|ing)?\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return TxnType.TRANSFER
        return null
    }

    /* ------------------------------------------------------------------ */
    /* UPI VPA                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * UPI VPA: prefix@suffix, e.g. "paytmqr6ykkc3@ptys", "39786a0b…@ptsbi".
     * The prefix may be bank-redacted ("*mnhd@ptys") or numeric ("11901111@cbin"),
     * so allow a leading '*' and digits anywhere in the prefix.
     */
    private val VPA_RE = Regex("""((?:\*[a-zA-Z0-9][\w.\-]{0,63}|[a-zA-Z0-9][\w.\-]{0,63})@[a-zA-Z][\w.\-]{1,30})""")

    fun extractVpa(body: String): String? {
        val m = VPA_RE.find(body) ?: return null
        return m.groupValues[1].lowercase()
    }

    /* ------------------------------------------------------------------ */
    /* Payment mode                                                        */
    /* ------------------------------------------------------------------ */

    fun extractMode(body: String, vpa: String?): PaymentMode {
        if (Regex("""\batm\b|\bcash\s*withdraw""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return PaymentMode.ATM
        if (Regex("""\brtgs\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return PaymentMode.RTGS
        if (Regex("""\bneft\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return PaymentMode.NEFT
        if (Regex("""\bimps\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return PaymentMode.IMPS
        if (Regex("""\bupi\b""", RegexOption.IGNORE_CASE).containsMatchIn(body) || vpa != null) return PaymentMode.UPI
        if (Regex("""\b(?:net\s*banking|internet\s*banking|online\s*banking)\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return PaymentMode.NETBANKING
        if (Regex("""\bcard\b""", RegexOption.IGNORE_CASE).containsMatchIn(body)) return PaymentMode.CARD
        return PaymentMode.UNKNOWN
    }

    /* ------------------------------------------------------------------ */
    /* Account reference                                                   */
    /* ------------------------------------------------------------------ */

    private val CARD_MASK_RE = Regex("""\b(?:credit|debit)\s+card\s*(?:ending(?:\s+with)?|no\.?|number)?\s*(?:xx|x{2,})?\s*(\d{4})\b""", RegexOption.IGNORE_CASE)

    /** Generic card mask: "HDFC Bank Card 7966", "card no.xx4502", "Card ending 1005". */
    private val GENERIC_CARD_RE = Regex("""\bcard\s*(?:no\.?\s*)?(?:ending(?:\s+with)?\s*)?(?:xx|x{2,})?\s*(\d{4})\b""", RegexOption.IGNORE_CASE)

    private val AC_MASK_RE = Regex("""\b(?:a\/c|acc(?:t|ount)?)\b\.?\s*(?:no\.?\s*)?(?:xx|x{2,})?\s*(\d{4}|\d{3})\b""", RegexOption.IGNORE_CASE)

    private val BANK_MASK_RE = Regex("""\bbank\s+(?:xx|x{2,})?\s*(\d{4}|\d{3})\b""", RegexOption.IGNORE_CASE)

    private val ATM_MASK_RE = Regex("""\b(?:xx|x{2,})\s*(\d{4})\b""", RegexOption.IGNORE_CASE)

    fun extractAccount(masked: String, sender: SenderInfo?): AccountRef? {
        val isCreditCard =
            Regex("""\bcredit\s+card\b""", RegexOption.IGNORE_CASE).containsMatchIn(masked) ||
                Regex("""\bblock\s+cc\b""", RegexOption.IGNORE_CASE).containsMatchIn(masked)

        var m = CARD_MASK_RE.find(masked)
        if (m != null) return AccountRef(if (isCreditCard) AccountType.CREDIT_CARD else AccountType.BANK, m.groupValues[1])

        // "your Card ending 1005" / "HDFC Bank Card 7966" — no credit/debit qualifier.
        m = GENERIC_CARD_RE.find(masked)
        if (m != null) {
            val type: AccountType = if (isCreditCard || sender?.kind == InstitutionKind.CARD) {
                AccountType.CREDIT_CARD
            } else if (sender?.kind == InstitutionKind.WALLET || Regex("""\bwallet\b""", RegexOption.IGNORE_CASE).containsMatchIn(masked)) {
                AccountType.WALLET
            } else {
                AccountType.BANK
            }
            return AccountRef(type, m.groupValues[1])
        }

        m = AC_MASK_RE.find(masked)
        if (m != null) return AccountRef(AccountType.BANK, m.groupValues[1])

        // "ICICI Bank XX666" — bare bank + mask, no A/c token.
        m = BANK_MASK_RE.find(masked)
        if (m != null) return AccountRef(AccountType.BANK, m.groupValues[1])

        // ATM withdrawal masks usually appear bare: "withdrawn at ATM XX1234".
        if (Regex("""\batm\b|withdraw""", RegexOption.IGNORE_CASE).containsMatchIn(masked)) {
            m = ATM_MASK_RE.find(masked)
            if (m != null) return AccountRef(AccountType.BANK, m.groupValues[1])
        }

        if (Regex("""\bwallet\b""", RegexOption.IGNORE_CASE).containsMatchIn(masked) || sender?.kind == InstitutionKind.WALLET) {
            return AccountRef(AccountType.WALLET, "")
        }
        if (Regex("""\bupi\b""", RegexOption.IGNORE_CASE).containsMatchIn(masked)) {
            return AccountRef(AccountType.UPI, "")
        }
        return null
    }

    /* ------------------------------------------------------------------ */
    /* Reference ID                                                        */
    /* ------------------------------------------------------------------ */

    private val RRN_RE = Regex("""\b(?:ref(?:\s*(?:no|number))?[.:\-\s]*|rrn[.:\-\s]*|upi[\/\s\-:]*)(\d{12})\b""", RegexOption.IGNORE_CASE)

    private val GENERIC_REF_RE = Regex("""\b(?:ref(?:\s*(?:no|number))?\s*[.:\-]*|txn\s*(?:id|no)?\s*[.:\-]*)([a-z]{0,4}\d{6,18})\b""", RegexOption.IGNORE_CASE)

    fun extractReference(body: String): String? {
        val m = RRN_RE.find(body)
        if (m != null) return m.groupValues[1]
        val g = GENERIC_REF_RE.find(body)
        return g?.groupValues?.get(1)
    }

    /* ------------------------------------------------------------------ */
    /* Merchant                                                            */
    /* ------------------------------------------------------------------ */

    /** Capture a merchant-looking token, stopping at punctuation / Ref / via / by UPI / on / AVLBAL / digits. */
    private val STOP = """(?=\s*(?:\.|,|\n|${'$'}|\bAVLBAL\b|\bref\b|\bvia\b|\busing\b|\bon\b|\bwith\b|\bby\b|\bupi\b|\d))"""
    private const val MERCHANT_CLASS = """[A-Za-z0-9&./_*'\- ]+?"""

    private class MerchantPattern(val label: String, val re: Regex)

    private val MERCHANT_PATTERNS: List<MerchantPattern> = listOf(
        // ICICI P2P/P2M debit: "... debited for Rs X on date; <counterparty> credited. UPI:ref"
        MerchantPattern("icici credited", Regex(""";\s*([A-Za-z][A-Za-z .&]{0,50}?)\s+credited\b""", RegexOption.IGNORE_CASE)),
        // ICICI credit: "... credited with Rs X on date from <counterparty> . UPI:ref"
        MerchantPattern("icici from", Regex("""\bfrom\s+([A-Za-z][A-Za-z .&]{0,50}?)\s*\.?\s*UPI\b""", RegexOption.IGNORE_CASE)),
        // HDFC card format: "Txn Rs.X On HDFC Bank Card 7966 At <payee> by UPI <ref>"
        MerchantPattern("at/by-upi", Regex("""\bat\s+([A-Za-z0-9*][\w.\-*/]{0,63}?)\s+by\s+upi\b""", RegexOption.IGNORE_CASE)),
        MerchantPattern("paid to", Regex("""\bpaid\s+to\s+([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
        MerchantPattern("towards", Regex("""\btowards\s+([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
        MerchantPattern("charged to", Regex("""\bcharged\s+to\s+([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
        MerchantPattern("info:", Regex("""\binfo\s*:\s*([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
        MerchantPattern("at", Regex("""\bat\s+([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
        MerchantPattern("transferred to", Regex("""\btransfer(?:red)?\s+to\s+([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
        MerchantPattern("to", Regex("""\bto\s+([A-Za-z0-9][$MERCHANT_CLASS]*?)""" + STOP, RegexOption.IGNORE_CASE)),
    )

    /** Captures that are account refs / boilerplate, not merchants. */
    private val MERCHANT_INVALID_RE = Regex("""^(?:your|my|the|a\/?c\b|xx|atm\b|rs\b|upi\b|wallet\b|card\b|a\/?c\s*no|dispute\b|call\b|block\b|sms\b)""", RegexOption.IGNORE_CASE)
    private val MERCHANT_HAS_MASK_RE = Regex("""\b(?:xx|x{2,})\s*\d{3,4}\b""", RegexOption.IGNORE_CASE)

    /** Pure numbers ("9" from "to 9215676766") and "NA" placeholders are never merchants. */
    private val MERCHANT_NUM_RE = Regex("""^\d+$""")

    fun extractMerchant(masked: String): String? {
        for (p in MERCHANT_PATTERNS) {
            val m = p.re.find(masked) ?: continue
            val candidate = Regex("""\s+""").replace(m.groupValues[1], " ").trim()
            if (candidate.isEmpty()) continue
            if (MERCHANT_INVALID_RE.containsMatchIn(candidate)) continue
            if (MERCHANT_HAS_MASK_RE.containsMatchIn(candidate)) continue // "A/c XX1234" etc.
            if (MERCHANT_NUM_RE.containsMatchIn(candidate)) continue // bare number, not a name
            if (Regex("""^n\/?a$""", RegexOption.IGNORE_CASE).containsMatchIn(candidate)) continue // "NA" / "N/A" placeholder
            return candidate
        }
        return null
    }

    /* ------------------------------------------------------------------ */
    /* Composite extraction                                                */
    /* ------------------------------------------------------------------ */

    data class Extraction(
        val type: TxnType,
        val amount: Double,
        val account: AccountRef?,
        val paymentMode: PaymentMode,
        val rawMerchant: String?,
        val upiVpa: String?,
        val referenceId: String?,
        val availableBalance: Double?,
    )

    /**
     * Run all field templates against a body. Returns null when the minimum bar
     * (amount + type) is not met — i.e. this is not a ledger message.
     */
    fun extract(body: String, sender: SenderInfo?): Extraction? {
        val availableBalance = extractBalance(body)
        val masked = maskBalance(body)

        val amount = extractAmount(masked)
        val type = extractType(masked)
        if (amount == null || type == null) return null

        val vpa = extractVpa(masked)
        val account = extractAccount(masked, sender)
        val paymentMode = extractMode(masked, vpa)

        val rawMerchant: String? = if (vpa != null) {
            // Keep the VPA exactly as it appeared (raw casing) as the merchant surface.
            VPA_RE.find(masked)?.groupValues?.get(1) ?: vpa
        } else {
            extractMerchant(masked)
        }

        val referenceId = extractReference(masked)

        return Extraction(
            type = type,
            amount = amount,
            account = account,
            paymentMode = paymentMode,
            rawMerchant = rawMerchant,
            upiVpa = vpa,
            referenceId = referenceId,
            availableBalance = availableBalance,
        )
    }
}
