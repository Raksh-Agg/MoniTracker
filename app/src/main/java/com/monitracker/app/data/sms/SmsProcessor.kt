package com.monitracker.app.data.sms

import android.content.Context
import android.util.Log
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.data.local.db.PaymentDao
import com.monitracker.app.monix.*
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class SmsProcessor(private val context: Context) {

    /** Vendor names the old parser produced for unknown counterparties. */
    private val GENERIC_VENDORS = setOf("unknown", "bank")

    private val db = MoniTrackerDatabase.getInstance(context)
    private val paymentDao = db.paymentDao()
    private val categoryUseCase = com.monitracker.app.domain.usecase.AutoCategorizeUseCase(
            db.merchantCategoryDao()
        )

    /** An SMS pulled from the inbox: body, sender and the provider's delivery
     *  timestamp, used when the body itself contains no parsable date.
     */
    data class ScannedSms(
        val body: String,
        val address: String?,
        val date: Long?,
    )

    /** Run the Monix pipeline over a raw SMS and persist the result. */
    suspend fun process(body: String, address: String? = null, smsDate: Long? = null): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val sms = RawSMS(address ?: "", body, smsDate ?: 0L)

                // Run the full Monix pipeline with empty LedgerContext (no prior txns for dedup
                // on first scan; dedup will refine as recentTransactions accumulate).
                val ctx = LedgerContext()
                val result = MonixParser.parseSMSWithTrace(sms, ctx)

                if (result.transaction == null) return@withContext false

                val txn = result.transaction

                // Dedup: if this SMS body was already processed, skip insert but
                // backfill any missing fields (sender, smsDate) from the new engine.
                val bodyHash = body.hashCode()
                if (paymentDao.existsBySmsRawHash(bodyHash)) {
                    // Backfill sender / smsDate if the old rows don't have them
                    val sender = address ?: txn.senderId
                    if (sender.isNotBlank()) {
                        paymentDao.backfillSender(bodyHash, sender)
                    }
                    if (smsDate != null) {
                        paymentDao.backfillSmsDate(bodyHash, smsDate)
                    }
                    return@withContext false
                }

                // Build notes string: store key Monix fields as JSON for future use.
                // Using StringBuilder.run to avoid template parsing issues.
                val notes = StringBuilder().apply {
                    append("\"vendor\":\"").append(txn.merchantName ?: txn.rawMerchant ?: "Unknown").append("\",")
                    append("\"amount\":").append(txn.amount).append(",")
                    append("\"type\":\"").append(txn.type.name).append("\",")
                    append("\"category\":\"").append(txn.category.label).append("\",")
                    append("\"upi_vpa\":\"").append(txn.upiVpa).append("\",")
                    append("\"reference_id\":\"").append(txn.referenceId).append("\",")
                    append("\"payment_mode\":\"").append(txn.paymentMode.name).append("\"")
                }.toString()

                // Map Monix ParsedTransaction → PaymentEntity using the original column set.
                val payment = PaymentEntity(
                    vendor = txn.merchantName ?: txn.rawMerchant ?: "Unknown",
                    amount = txn.amount,
                    type = txn.type.name,
                    category = txn.category.label,
                    timestamp = txn.timestamp,
                    smsRaw = body,
                    smsRawHash = body.hashCode(),
                    sender = txn.senderId,
                    smsDate = smsDate ?: txn.timestamp,
                    paymentMethod = txn.paymentMode.name,
                    notes = notes,
                )

                paymentDao.insert(payment)

                // Teach the categorizer so future SMS from this vendor auto-categorize
                categoryUseCase.learnCategory((txn.merchantName ?: txn.rawMerchant ?: "Unknown").lowercase(), txn.category.label)

                true
            } catch (e: Exception) {
                android.util.Log.e("SmsProcessor", "Failed to process SMS with Monix pipeline", e)
                false
            }
        }
    }

    suspend fun processBatch(bodies: List<ScannedSms>): Int {
        var count = 0
        for (sms in bodies) {
            if (process(sms.body, sms.address, sms.date)) count++
        }
        return count
    }

    /**
     * Like [processBatch] but reports WHY each message was skipped.
     * Used by the inbox scanner so scan results are debuggable.
     */
    data class DiagStats(
        val alreadyKnown: Int,
        val notParseable: Int,
        val failed: Int,
        val inserted: Int,
        /** A few bodies that failed to parse, for logging. */
        val unparseableSamples: List<String>
    )

    /** Like [diagnoseBatch] but for the Monix pipeline. */
    suspend fun diagnoseBatch(bodies: List<ScannedSms>): DiagStats {
        var known = 0
        var unparseable = 0
        var failed = 0
        var inserted = 0
        val unparseableSamples = mutableListOf<String>()

        for (sms in bodies) {
            val body = sms.body
            try {
                val smsRaw = RawSMS(sms.address ?: "", body, sms.date ?: 0L)
                val result = MonixParser.parseSMSWithTrace(RawSMS(sms.address ?: "", body, sms.date ?: 0L), LedgerContext())
                if (result.transaction == null) {
                    unparseable++
                    if (unparseableSamples.size < 5) {
                        unparseableSamples.add(body.replace(Regex("\\s+"), " ").trim().take(140))
                    }
                    continue
                }

                val txn = result.transaction

                // Dedup
                val bodyHash = body.hashCode()
                if (paymentDao.existsBySmsRawHash(bodyHash)) {
                    continue
                }

                // Build notes string same way
                val notes = StringBuilder().apply {
                    append("\"vendor\":\"").append(txn.merchantName ?: txn.rawMerchant ?: "Unknown").append("\",")
                    append("\"amount\":").append(txn.amount).append(",")
                    append("\"type\":\"").append(txn.type.name).append("\",")
                    append("\"category\":\"").append(txn.category.label).append("\",")
                    append("\"upi_vpa\":\"").append(txn.upiVpa).append("\",")
                    append("\"reference_id\":\"").append(txn.referenceId).append("\",")
                    append("\"payment_mode\":\"").append(txn.paymentMode.name).append("\"")
                }.toString()

                val payment = PaymentEntity(
                    vendor = txn.merchantName ?: txn.rawMerchant ?: "Unknown",
                    amount = txn.amount,
                    type = txn.type.name,
                    category = txn.category.label,
                    timestamp = txn.timestamp,
                    smsRaw = body,
                    smsRawHash = body.hashCode(),
                    sender = txn.senderId,
                    smsDate = sms.date,
                    paymentMethod = txn.paymentMode.name,
                    notes = notes,
                )

                paymentDao.insert(payment)
                known++
                inserted++
            } catch (e: Exception) {
                failed++
                android.util.Log.e("SmsProcessor", "Failed to process SMS", e)
            }
        }

        android.util.Log.i(
            "SmsProcessor",
            "Diagnose done: $known known, $unparseable unparseable, $failed failed, $inserted inserted"
        )
        return DiagStats(known, unparseable, failed, inserted, unparseableSamples)
    }
}