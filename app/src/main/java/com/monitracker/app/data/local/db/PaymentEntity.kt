package com.monitracker.app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.monitracker.app.domain.model.TransactionType

@Entity(
    tableName = "payments",
    indices = [Index("smsRawHash"), Index("timestamp")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vendor: String = "",
    val amount: Double = 0.0,
    val type: String = TransactionType.DEBIT.name,
    val category: String = "Uncategorized",
    val timestamp: Long = System.currentTimeMillis(),
    val smsRaw: String = "",
    val smsRawHash: Int = 0,
    val sender: String = "",
    /** When the SMS was actually delivered by the provider (exact time). */
    val smsDate: Long? = null,
    /** Payment mode resolved by the Monix engine (UPI / CARD / NEFT / IMPS / …). */
    val paymentMethod: String = "",
    /** User-editable free-form notes. Never used for parser metadata. */
    val notes: String = "",
    val isExcluded: Boolean = false,

    // --- Monix-extracted SMS fields (v7 columns) ---

    /** Institution resolved from the DLT suffix registry, e.g. "HDFC Bank". Null for unknown senders. */
    val institution: String? = null,
    /** Account reference (mask/last digits) as stated in the SMS, e.g. "XX1234". */
    val accountMask: String = "",
    /** Raw merchant text exactly as extracted from the message body. */
    val rawMerchant: String? = null,
    /** Normalized human-friendly merchant name from the Monix dictionary, e.g. "Flipkart". */
    val merchantName: String? = null,
    /** UPI VPA present in the message, lowercase, e.g. "swiggy@ybl". */
    val upiVpa: String? = null,
    /** 12-digit UPI RRN preferred, else the bank reference number. */
    val referenceId: String? = null,
    /** Available balance stated in the SMS, in rupees. */
    val availableBalance: Double? = null,
    /** True when the reconciler paired this txn with an opposite leg (internal transfer). */
    val isSelfTransfer: Boolean = false,
    /** True when a later REFUND entry cancelled this transaction. */
    val isReversed: Boolean = false,
    /** For REFUND entries: the txn id of the earlier transaction this refund cancelled. */
    val reversesTxnId: String? = null,
    /** True when the sender's DLT suffix is not a registered bank/card/wallet. */
    val senderUnknown: Boolean = false,
    /** 0–1 score based on how many fields the extractor confidently recovered. */
    val confidence: Double = 0.5,
    /** Deterministic Monix id derived from sender + timestamp + body (exact dedup). */
    val txnId: String = "",

    // --- v8 column ---

    /** Stable per-merchant identifier used for majority voting across past
     *  transactions: UPI VPA, else rawMerchant, else merchantName, else ""
     *  (no merchant address → no map lookup, normal fill-in). */
    val merchantKey: String = "",

    // --- v10 column ---

    /** Part of the contiguous "reviewed" span the user marked by long-pressing
     *  a transaction (feature toggleable in Settings). */
    val isHighlighted: Boolean = false
)
