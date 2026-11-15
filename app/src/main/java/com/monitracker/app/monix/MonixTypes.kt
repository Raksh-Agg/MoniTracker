/**
 * Core type definitions for the Monix SMS parsing engine.
 * Verbatim Kotlin port of src/types/index.ts — all public contracts live here
 * so every stage shares one vocabulary.
 */
package com.monitracker.app.monix

/** Raw inbound SMS payload as delivered by the OS / SMS gateway. */
data class RawSMS(
    /** DLT/TRAI sender header, e.g. "AD-HDFCBK", or an arbitrary sender string. */
    val sender: String,
    /** Full message body. */
    val body: String,
    /** Epoch timestamp in SECONDS (Android SMS convention). Milliseconds tolerated defensively. */
    val timestamp: Long,
)

enum class TxnType { DEBIT, CREDIT, REFUND, TRANSFER }

enum class AccountType { BANK, CREDIT_CARD, UPI, WALLET }

enum class PaymentMode { UPI, CARD, NEFT, IMPS, RTGS, ATM, NETBANKING, UNKNOWN }

enum class Category(val label: String) {
    FOOD_AND_DINING("Food & Dining"),
    GROCERIES("Groceries"),
    TRANSPORT_AND_FUEL("Transport & Fuel"),
    TRIPS("Trips"),
    SPORTS("Sports"),
    SHOPPING("Shopping"),
    BILLS_AND_UTILITIES("Bills & Utilities"),
    ENTERTAINMENT("Entertainment"),
    HEALTH_AND_PHARMACY("Health & Pharmacy"),
    INVESTMENTS_AND_EMI("Investments & EMI"),
    TRANSFERS("Transfers"),
    OTHER("Other"),
    UNCATEGORIZED("Uncategorized");

    companion object {
        fun fromLabel(label: String): Category? = entries.firstOrNull { it.label == label }
    }
}

/** Account reference extracted from the message (masked — never store full numbers). */
data class AccountRef(
    val type: AccountType,
    /** Last 3–4 digits, e.g. "1234". Empty string when the message gave no mask. */
    val mask: String,
)

/** Final structured ledger entry produced by the engine. */
data class ParsedTransaction(
    /** Deterministic id derived from sender + timestamp + body. */
    val id: String,
    /** Raw sender header as received, e.g. "AD-HDFCBK". */
    val senderId: String,
    /** Institution resolved from the DLT suffix registry, e.g. "HDFC Bank". Null for unknown suffixes. */
    val institution: String?,
    val type: TxnType,
    val amount: Double,
    val account: AccountRef?,
    val paymentMode: PaymentMode,
    /** Merchant/person text exactly as it appeared in the message. */
    val rawMerchant: String?,
    /** Normalized, human-friendly merchant name, e.g. "Flipkart". Null if none. */
    var merchantName: String?,
    /** UPI VPA if one was present, lowercase, e.g. "swiggy@ybl". */
    val upiVpa: String?,
    /** 12-digit UPI RRN preferred, else bank reference number. */
    val referenceId: String?,
    val availableBalance: Double?,
    var category: Category,
    /** True when reconciler paired this txn with an opposite leg (internal transfer). */
    var isSelfTransfer: Boolean,
    /** True when a later REFUND entry cancelled this transaction (in place). */
    var isReversed: Boolean,
    /** For REFUND entries: id of the earlier transaction this refund cancelled, else null. */
    var reversesTxnId: String?,
    /** True when the sender's DLT suffix is not registered as bank/card/wallet. */
    val senderUnknown: Boolean,
    /** 0–1 score based on how many fields the extractor confidently recovered. */
    val confidence: Double,
    /** Normalized epoch timestamp in MILLISECONDS. */
    val timestamp: Long,
)

/** A user-defined override rule: exact match on any merchant surface. */
data class UserRule(
    /** Exact (case-insensitive) match against rawMerchant, upiVpa, or merchantName. */
    val match: String,
    val category: Category,
)

/**
 * Caller-owned state. The engine stays stateless/pure:
 * the caller feeds recently parsed transactions back in for dedup/self-transfer
 * detection and supplies any user override rules.
 */
data class LedgerContext(
    /** Previously parsed transactions (most recent first or any order — window math is absolute). */
    val recentTransactions: MutableList<ParsedTransaction> = mutableListOf(),
    /** Highest-priority categorization overrides. */
    val userRules: List<UserRule> = emptyList(),
)

/** One pipeline stage result for tracing/debugging. */
data class StageTrace(
    val stage: String,
    val passed: Boolean,
    /** Success detail, e.g. resolved institution or matched category. */
    val detail: String? = null,
    /** Drop reason when the stage failed. */
    val reason: String? = null,
)

data class ParseResult(
    val transaction: ParsedTransaction?,
    val trace: List<StageTrace>,
)

/** DLT suffix registry entry shape (banks.json). */
enum class InstitutionKind { BANK, CARD, WALLET }

data class InstitutionEntry(
    val name: String,
    val kind: InstitutionKind,
)
