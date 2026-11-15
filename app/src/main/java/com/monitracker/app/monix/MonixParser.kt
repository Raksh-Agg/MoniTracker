/**
 * Monix — Indian Bank & UPI transaction SMS parsing engine (public API).
 * Verbatim Kotlin port of src/index.ts.
 *
 * Pipeline:
 *   1. senderFilter  — TRAI/DLT header validation + institution resolution
 *   2. noiseFilter   — OTP / failed / collect / statement / promo discarder
 *   3. extractor     — template-driven field extraction
 *   4. reconciler    — self-transfer pairing + duplicate suppression
 *   5. categorizer   — merchant normalization + hierarchical categorization
 *
 * Zero runtime dependencies. The engine is stateless: pass a LedgerContext to
 * enable dedup/self-transfer detection and user override rules.
 */
package com.monitracker.app.monix

object MonixParser {

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

    /** Accept seconds (Android convention); tolerate milliseconds defensively. */
    fun normalizeTimestamp(ts: Long): Long = if (ts < 10_000_000_000L) ts * 1000 else ts

    /** FNV-1a 32-bit hash -> 8-char hex, for deterministic transaction ids. */
    private fun fnv1a(input: String): String {
        var h: Int = 0x811c9dc5.toInt() // FNV offset basis (bit pattern preserved)
        for (i in input.indices) {
            h = h xor input[i].code
            h *= 0x01000193 // Int multiply wraps, identical to JS Math.imul semantics
        }
        return (h.toLong() and 0xFFFFFFFFL).toString(16).padStart(8, '0')
    }

    /**
     * Deterministic id for a message. Encodes sender + exact body + timestamp, so
     * two ids are equal if and only if the SAME message arrived at the SAME time
     * from the same sender — the definition of a true re-sent duplicate.
     */
    private fun makeId(sms: RawSMS, tsMs: Long): String {
        val key = "${sms.sender.uppercase()}|$tsMs|${sms.body}"
        return "txn_${fnv1a(key)}"
    }

    private fun computeConfidence(ex: Extractor.Extraction): Double {
        var c = 0.5
        c += 0.1 // amount — guaranteed when extract() succeeds
        c += 0.1 // type — guaranteed when extract() succeeds
        if (ex.account != null) c += 0.1
        if (ex.referenceId != null) c += 0.1
        if (ex.rawMerchant != null) c += 0.1
        return Math.min(1.0, Math.round(c * 100) / 100.0)
    }

    /* ------------------------------------------------------------------ */
    /* Pipeline                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * Full pipeline with per-stage tracing. Use this variant to inspect exactly
     * where a message was kept or dropped; parseSMS() is a thin wrapper over it.
     */
    fun parseSMSWithTrace(sms: RawSMS, context: LedgerContext = LedgerContext()): ParseResult {
        val trace = mutableListOf<StageTrace>()

        /* ---- Stage 1: sender gatekeeper ---- */
        val senderResult = SenderFilter.filterSender(sms.sender)
        val senderInfo = senderResult.info
        trace.add(
            StageTrace(
                stage = "sender",
                passed = senderResult.pass,
                detail = if (senderResult.pass) {
                    "${senderInfo?.institution ?: "unknown institution"} (suffix ${senderInfo?.suffix})"
                } else null,
                reason = senderResult.reason,
            ),
        )
        if (!senderResult.pass) return ParseResult(null, trace)

        /* ---- Stage 2: noise discarder ---- */
        val noiseResult = NoiseFilter.isNoise(sms.body)
        trace.add(
            StageTrace(
                stage = "noise",
                passed = !noiseResult.noise,
                detail = if (noiseResult.noise) null else "no noise rule matched",
                reason = noiseResult.reason,
            ),
        )
        if (noiseResult.noise) return ParseResult(null, trace)

        /* ---- Stage 3: extraction ---- */
        val ex = Extractor.extract(sms.body, senderInfo)
        trace.add(
            StageTrace(
                stage = "extract",
                passed = ex != null,
                detail = ex?.let {
                    val acc = it.account?.let { a -> " | ${a.type}${if (a.mask.isNotEmpty()) " XX${a.mask}" else ""}" } ?: ""
                    val merch = it.rawMerchant?.let { r -> " | $r" } ?: ""
                    "${it.type} ₹${it.amount} | mode ${it.paymentMode}$acc$merch"
                },
                reason = if (ex == null) "no amount + type pair found — not a ledger message" else null,
            ),
        )
        if (ex == null) return ParseResult(null, trace)

        val tsMs = normalizeTimestamp(sms.timestamp)
        val txn = ParsedTransaction(
            id = makeId(sms, tsMs),
            senderId = sms.sender,
            institution = senderInfo?.institution,
            type = ex.type,
            amount = ex.amount,
            account = ex.account,
            paymentMode = ex.paymentMode,
            rawMerchant = ex.rawMerchant,
            merchantName = null,
            upiVpa = ex.upiVpa,
            referenceId = ex.referenceId,
            availableBalance = ex.availableBalance,
            category = Category.UNCATEGORIZED,
            isSelfTransfer = false,
            isReversed = false,
            reversesTxnId = null,
            senderUnknown = senderInfo == null || senderInfo.kind == null,
            confidence = computeConfidence(ex),
            timestamp = tsMs,
        )

        // Normalize merchant before reconcile so downstream sees a clean name.
        val normalized = Categorizer.normalizeMerchant(ex.rawMerchant)
        txn.merchantName = normalized?.let { Categorizer.toDisplayName(it) }

        /* ---- Stage 4: reconciliation ---- */
        val rec = Reconciler.reconcile(txn, context)
        trace.add(
            StageTrace(
                stage = "reconcile",
                passed = rec.transaction != null,
                detail = rec.transaction?.let { rec.reason },
                reason = if (rec.transaction == null) rec.reason else null,
            ),
        )
        if (rec.transaction == null) return ParseResult(null, trace)

        /* ---- Stage 5: categorization ---- */
        val finalTxn = rec.transaction
        finalTxn.category = Categorizer.categorize(finalTxn, context.userRules)
        trace.add(StageTrace(stage = "categorize", passed = true, detail = finalTxn.category.label))

        return ParseResult(finalTxn, trace)
    }

    /**
     * Parse a raw SMS into a structured, deduplicated, categorized ledger entry.
     * Returns null when the message is non-transactional, noise, or a duplicate.
     */
    fun parseSMS(sms: RawSMS, context: LedgerContext = LedgerContext()): ParsedTransaction? =
        parseSMSWithTrace(sms, context).transaction
}
