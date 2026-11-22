package com.monitracker.app.data.sms

import android.content.Context
import android.util.Log
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.monix.*
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.json.JSONObject

class SmsProcessor(private val context: Context) {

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

    /** Stable per-merchant identifier for majority voting: UPI VPA when
     *  present, else the raw merchant, else the merchant name; "" when the
     *  message carries no merchant address at all. */
    private fun merchantKeyOf(txn: ParsedTransaction): String =
        txn.upiVpa?.trim()?.takeIf { it.isNotEmpty() }?.lowercase()
            ?: txn.rawMerchant?.trim()?.takeIf { it.isNotEmpty() }?.lowercase()
            ?: txn.merchantName?.trim()?.takeIf { it.isNotEmpty() }?.lowercase()
            ?: ""

    /** If this merchant address already has history, apply the majority-used
     *  vendor name and category; otherwise keep the engine's normal fill-in. */
    private suspend fun applyMajority(entity: PaymentEntity): PaymentEntity {
        val key = entity.merchantKey
        if (key.isBlank()) return entity
        var out = entity
        paymentDao.getMajorityVendor(key)?.let { out = out.copy(vendor = it) }
        paymentDao.getMajorityCategory(key)?.let { out = out.copy(category = it) }
        return out
    }

    /** Fuel-station markers used to split the engine's TRANSPORT_AND_FUEL
     *  category into the app's two categories: "Fuel" vs "Transport". */
    private val fuelKeywords = listOf(
        "fuel", "petrol", "diesel", "indian oil", "indianoil", "hpcl",
        "bharat petroleum", "bpcl", "shell", "hp petrol"
    )

    private fun isFuelMerchant(txn: ParsedTransaction): Boolean {
        val text = listOfNotNull(txn.merchantName, txn.rawMerchant, txn.upiVpa, txn.senderId)
            .joinToString(" ").lowercase()
        return fuelKeywords.any { text.contains(it) }
    }

    /** Utility-provider markers used to split the engine's BILLS_AND_UTILITIES
     *  category into "Utilities" (electricity/water/gas/taxes) vs "Bills"
     *  (recharges, DTH, broadband, insurance, rent…). */
    private val utilityKeywords = listOf(
        "electric", "water", "piped gas", "gas bill", "gas", "municipal", "property tax",
        "corporation tax", "bescom", "mseb", "msedcl", "tneb", "bwssb",
        "torrent power", "adani electricity", "adani power", "adani gas",
        "indraprastha gas", "igl", "mahanagar gas", "mgl", "gail",
        "maintenance", "society"
    )

    private fun isUtilityMerchant(txn: ParsedTransaction): Boolean {
        val text = listOfNotNull(txn.merchantName, txn.rawMerchant, txn.upiVpa, txn.senderId)
            .joinToString(" ").lowercase()
        return utilityKeywords.any { text.contains(it) }
    }

    /** App-facing category for a Monix result: TRANSPORT_AND_FUEL is split
     *  into "Fuel" (petrol pumps) vs "Transport" (cabs/metro/…), and
     *  BILLS_AND_UTILITIES into "Utilities" vs "Bills". */
    private fun appCategoryOf(txn: ParsedTransaction): String = when (txn.category) {
        Category.TRANSPORT_AND_FUEL -> if (isFuelMerchant(txn)) "Fuel" else "Transport"
        Category.BILLS_AND_UTILITIES -> if (isUtilityMerchant(txn)) "Utilities" else "Bills"
        else -> txn.category.label
    }

    /** Map a Monix result onto the full v7 column set. Every field the engine
     *  extracted gets its own column — nothing is hidden in `notes`. */
    private fun toEntity(
        txn: ParsedTransaction,
        body: String,
        address: String?,
        smsDate: Long?,
    ): PaymentEntity = PaymentEntity(
        vendor = txn.merchantName ?: txn.rawMerchant ?: "Unknown",
        amount = txn.amount,
        type = txn.type.name,
        category = appCategoryOf(txn),
        timestamp = txn.timestamp,
        smsRaw = body,
        smsRawHash = body.hashCode(),
        sender = txn.senderId,
        smsDate = smsDate ?: txn.timestamp,
        paymentMethod = txn.paymentMode.name,
        notes = "",
        merchantKey = merchantKeyOf(txn),
        // Unregistered senders are auto-excluded from totals.
        isExcluded = txn.senderUnknown,
        institution = txn.institution,
        accountMask = txn.account?.mask ?: "",
        rawMerchant = txn.rawMerchant,
        merchantName = txn.merchantName,
        upiVpa = txn.upiVpa,
        referenceId = txn.referenceId,
        availableBalance = txn.availableBalance,
        isSelfTransfer = txn.isSelfTransfer,
        isReversed = txn.isReversed,
        reversesTxnId = txn.reversesTxnId,
        senderUnknown = txn.senderUnknown,
        confidence = txn.confidence,
        txnId = txn.id
    )

    /** Run the Monix pipeline over a raw SMS and persist the result. */
    suspend fun process(body: String, address: String? = null, smsDate: Long? = null): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val sms = RawSMS(address ?: "", body, smsDate ?: 0L)
                val ctx = LedgerContext()
                val result = MonixParser.parseSMSWithTrace(sms, ctx)

                if (result.transaction == null) return@withContext false

                val txn = result.transaction

                // Dedup: if this SMS body was already processed, skip insert but
                // backfill any missing fields (sender, smsDate).
                val bodyHash = body.hashCode()
                if (paymentDao.existsBySmsRawHash(bodyHash)) {
                    val sender = address ?: txn.senderId
                    if (sender.isNotBlank()) {
                        paymentDao.backfillSender(bodyHash, sender)
                    }
                    if (smsDate != null) {
                        paymentDao.backfillSmsDate(bodyHash, smsDate)
                    }
                    return@withContext false
                }

                paymentDao.insert(applyMajority(toEntity(txn, body, address, smsDate)))

                // Teach the categorizer so future SMS from this vendor auto-categorize
                categoryUseCase.learnCategory(
                    (txn.merchantName ?: txn.rawMerchant ?: txn.senderId).lowercase(),
                    appCategoryOf(txn)
                )

                true
            } catch (e: Exception) {
                Log.e("SmsProcessor", "Failed to process SMS with Monix pipeline", e)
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
     * Reports WHY each message was skipped — used by the inbox scanner so
     * scan results are debuggable.
     */
    data class DiagStats(
        val alreadyKnown: Int,
        val notParseable: Int,
        val failed: Int,
        val inserted: Int,
        /** A few bodies that failed to parse, for logging. */
        val unparseableSamples: List<String>
    )

    suspend fun diagnoseBatch(bodies: List<ScannedSms>): DiagStats {
        var unparseable = 0
        var failed = 0
        var inserted = 0
        val unparseableSamples = mutableListOf<String>()

        for (sms in bodies) {
            val body = sms.body
            try {
                val result = MonixParser.parseSMSWithTrace(
                    RawSMS(sms.address ?: "", body, sms.date ?: 0L),
                    LedgerContext()
                )
                if (result.transaction == null) {
                    unparseable++
                    if (unparseableSamples.size < 5) {
                        unparseableSamples.add(body.replace(Regex("\\s+"), " ").trim().take(140))
                    }
                    continue
                }

                val txn = result.transaction

                // Dedup
                if (paymentDao.existsBySmsRawHash(body.hashCode())) {
                    continue
                }

                paymentDao.insert(toEntity(txn, body, sms.address, sms.date))
                inserted++
            } catch (e: Exception) {
                failed++
                Log.e("SmsProcessor", "Failed to process SMS", e)
            }
        }

        Log.i(
            "SmsProcessor",
            "Diagnose done: $inserted inserted, $unparseable unparseable, $failed failed"
        )
        return DiagStats(0, unparseable, failed, inserted, unparseableSamples)
    }

    /** Result of a full re-evaluation sweep over the inbox. */
    data class ReEvalStats(
        val insertedNew: Int,
        val replacedLegacy: Int,
        val removedLegacy: Int,
        val keptFresh: Int,
        val notParseable: Int,
        val failed: Int
    )

    /**
     * Full re-evaluation: re-runs Monix over EVERY inbox message and re-filters
     * rows already in the DB (which the insert-time dedup path never touches).
     *
     *  - No row yet  -> parsed and inserted like normal.
     *  - Legacy row (old pre-Monix parser, `txnId` empty) -> deleted; if Monix
     *    now parses the body a fresh row is stored in its place. The user's
     *    manual state (isExcluded, notes) is carried over; everything else
     *    (vendor, amount, category, Monix columns) comes from the engine.
     *  - Row already Monix-parsed -> left alone, only sender/date backfilled.
     *  - Monix cannot parse the body -> any legacy row for it is removed
     *    (e.g. marketing "NeuCoins" credit rows the old parser invented).
     */
    suspend fun reevaluateBatch(bodies: List<ScannedSms>): ReEvalStats =
        withContext(Dispatchers.IO) {
            var insertedNew = 0
            var replacedLegacy = 0
            var removedLegacy = 0
            var keptFresh = 0
            var notParseable = 0
            var failed = 0
            // Shared ledger so self-transfer / reversal detection sees the batch.
            val ctx = LedgerContext()

            // Repair first: unregistered senders are always excluded.
            paymentDao.excludeUnknownSenders()

            for (sms in bodies) {
                try {
                    val result = MonixParser.parseSMSWithTrace(
                        RawSMS(sms.address ?: "", sms.body, sms.date ?: 0L),
                        ctx
                    )
                    val txn = result.transaction
                    if (txn != null) ctx.recentTransactions.add(0, txn)
                    val hash = sms.body.hashCode()
                    val existing = paymentDao.getBySmsRawHash(hash)

                    if (txn == null) {
                        // Not a ledger message under the current engine.
                        // Drop legacy rows invented by the old parser.
                        val legacy = existing.filter { it.txnId.isBlank() }
                        if (legacy.isNotEmpty()) {
                            paymentDao.deleteBySmsRawHash(hash)
                            removedLegacy += legacy.size
                        }
                        notParseable++
                        continue
                    }

                    val legacyRows = existing.filter { it.txnId.isBlank() }
                    when {
                        existing.isEmpty() -> {
                            paymentDao.insert(applyMajority(toEntity(txn, sms.body, sms.address, sms.date)))
                            categoryUseCase.learnCategory(
                                (txn.merchantName ?: txn.rawMerchant ?: txn.senderId).lowercase(),
                                appCategoryOf(txn)
                            )
                            insertedNew++
                        }
                        legacyRows.isNotEmpty() -> {
                            // Preserve what the user set by hand.
                            val excluded = legacyRows.any { it.isExcluded }
                            val notes = legacyRows
                                .firstOrNull { it.notes.isNotBlank() }?.notes ?: ""
                            paymentDao.deleteBySmsRawHash(hash)
                            // Vote AFTER deleting the legacy rows so their old
                            // junk vendor/category names don't skew the majority.
                            var fresh = toEntity(txn, sms.body, sms.address, sms.date)
                            val key = fresh.merchantKey
                            if (key.isNotBlank()) {
                                paymentDao.getMajorityVendor(key)?.let { fresh = fresh.copy(vendor = it) }
                                paymentDao.getMajorityCategory(key)?.let { fresh = fresh.copy(category = it) }
                            }
                            paymentDao.insert(
                                fresh
                                    // Unknown senders stay auto-excluded even
                                    // when the legacy row wasn't flagged.
                                    .copy(isExcluded = excluded || txn.senderUnknown, notes = notes)
                            )
                            replacedLegacy += existing.size
                        }
                        else -> {
                            // Already a Monix-fresh row: dedup as usual.
                            val sender = sms.address ?: txn.senderId
                            if (sender.isNotBlank()) {
                                paymentDao.backfillSender(hash, sender)
                            }
                            if (sms.date != null) {
                                paymentDao.backfillSmsDate(hash, sms.date)
                            }
                            keptFresh++
                        }
                    }
                } catch (e: Exception) {
                    failed++
                    Log.e("SmsProcessor", "Failed to re-evaluate SMS", e)
                }
            }

            Log.i(
                "SmsProcessor",
                "Re-evaluate done: $insertedNew new, $replacedLegacy replaced," +
                    " $removedLegacy removed, $keptFresh kept, $notParseable unparsed," +
                    " $failed failed"
            )
            ReEvalStats(
                insertedNew, replacedLegacy, removedLegacy,
                keptFresh, notParseable, failed
            )
        }

    /**
     * One-time repair for rows written by older builds, whose extra Monix
     * fields were crammed into `notes` as a JSON-ish blob. Moves VPA /
     * reference id / payment mode into their real columns and clears `notes`
     * so the user's own notes start clean. Safe to call on every launch —
     * it no-ops once no candidate rows remain.
     */
    suspend fun backfillFromNotes(): Int = withContext(Dispatchers.IO) {
        val rows = paymentDao.getNotesJsonCandidates()
        var updated = 0
        for (row in rows) {
            try {
                // The legacy blob was written without enclosing braces.
                val json = JSONObject("{${row.notes}}")
                fun clean(key: String): String? =
                    json.optString(key).takeIf { it.isNotBlank() && it != "null" }
                paymentDao.update(
                    row.copy(
                        upiVpa = clean("upi_vpa"),
                        referenceId = clean("reference_id"),
                        paymentMethod = clean("payment_mode") ?: row.paymentMethod,
                        notes = ""
                    )
                )
                updated++
            } catch (e: Exception) {
                // Malformed blob — leave the row untouched.
                Log.w("SmsProcessor", "Notes backfill skipped for row ${row.id}", e)
            }
        }
        if (updated > 0) Log.i("SmsProcessor", "Backfilled $updated rows from notes JSON")
        updated
    }
}
