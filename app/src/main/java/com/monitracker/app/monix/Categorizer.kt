/**
 * Stage 5 — Merchant Normalization & Hierarchical Categorizer.
 * Verbatim Kotlin port of src/parser/categorizer.ts.
 *
 * Priority:
 *   1. User override rules (exact match on rawMerchant / upiVpa / merchantName)
 *   2. Built-in Indian merchant dictionary (merchants.json)
 *   3. Heuristics — self-transfer -> Transfers, ATM -> Transfers,
 *      UPI with unmatched VPA -> Transfers, otherwise Uncategorized.
 */
package com.monitracker.app.monix

object Categorizer {

    /* ------------------------------------------------------------------ */
    /* Normalizer                                                          */
    /* ------------------------------------------------------------------ */

    private val GATEWAY_ANCHORED_RE = Regex(
        "^(?:" + MonixMerchants.gatewayPrefixes.joinToString("|") + ")\\d*\\s*[*\\-]?\\s*",
        RegexOption.IGNORE_CASE,
    )

    private val VPA_HANDLE_RE = Regex("@[\\w.\\-]+")

    private val PUNCT_TO_SPACE_RE = Regex("[_*\\-.]+")

    /** Corporate suffixes stripped repeatedly from the tail (e.g. "FLIPKART INDIA" -> "FLIPKART"). */
    private val SUFFIX_TAIL_RE = Regex(
        """(?:\s+(?:pvt\.?|private)\s*)?(?:\s+(?:ltd\.?|limited|llp))${'$'}|\s+(?:india|ind\.?)${'$'}""",
        RegexOption.IGNORE_CASE,
    )

    fun normalizeMerchant(raw: String?): String? {
        if (raw == null) return null
        var s = raw.uppercase()

        // Strip UPI handles: "ZOMATO@paytm" -> "ZOMATO"; "VIRAJ_SHARMA@ybl" -> "VIRAJ_SHARMA".
        s = VPA_HANDLE_RE.replace(s, "")
        // Strip payment gateway prefixes anywhere at the start: "RAZORPAY*FLIPKART" -> "FLIPKART".
        s = GATEWAY_ANCHORED_RE.replace(s, "")
        // Separate punctuation glued tokens: "SWIGGY_BLR" -> "SWIGGY BLR".
        s = PUNCT_TO_SPACE_RE.replace(s, " ").trim()

        var prev: String? = null
        while (s != prev) {
            prev = s
            s = SUFFIX_TAIL_RE.replace(s, "").trim()
        }

        s = Regex("\\s+").replace(s, " ").trim()
        return s.ifEmpty { null }
    }

    /** Human-friendly display name from a normalized uppercase merchant. */
    fun toDisplayName(normalized: String): String =
        Regex("\\b[a-z]").replace(normalized.lowercase()) { it.value.uppercase() }

    /* ------------------------------------------------------------------ */
    /* Dictionary matching                                                 */
    /* ------------------------------------------------------------------ */

    /** Short keywords (<=4 chars) must match on word boundaries to avoid false positives. */
    private fun keywordHit(keyword: String, hay: String): Boolean {
        val k = keyword.uppercase()
        if (k.length <= 4) {
            val escaped = buildString {
                for (c in k) {
                    if (c in "\\.*+?^[]{}()|$") append('\\')
                    append(c)
                }
            }
            return Regex("\\b" + escaped + "\\b", RegexOption.IGNORE_CASE).containsMatchIn(hay)
        }
        return hay.contains(k)
    }

    fun matchDictionary(vararg surfaces: String?): Category? {
        val hay = surfaces.filterNotNull().joinToString(" ").uppercase()
        if (hay.isEmpty()) return null
        for (entry in MonixMerchants.merchants) {
            for (kw in entry.keywords) {
                if (keywordHit(kw, hay)) return entry.category
            }
        }
        return null
    }

    /* ------------------------------------------------------------------ */
    /* Categorizer                                                         */
    /* ------------------------------------------------------------------ */

    fun categorize(txn: ParsedTransaction, userRules: List<UserRule>?): Category {
        /** Comparison surface: uppercase, separators -> spaces, so "LANDLORD_SHARMA",
         *  "LANDLORD_SHARMA@okaxis" and "Landlord Sharma" all collapse together. */
        val surfaces = listOfNotNull(
            txn.rawMerchant,
            txn.merchantName,
            txn.upiVpa,
            txn.upiVpa?.substringBefore('@'),
        ).map { it.uppercase().replace(Regex("[_*\\-.]+"), " ").trim() }
        val vpaUpper = txn.upiVpa?.uppercase()

        /* ---- Tier 1: user override rules (exact match) ---- */
        if (userRules != null) {
            for (rule in userRules) {
                val r = rule.match.uppercase().replace(Regex("[_*\\-.]+"), " ").trim()
                if (r in surfaces) return rule.category
            }
        }

        /* ---- Engine-level: internal transfers ---- */
        if (txn.isSelfTransfer || txn.type == TxnType.TRANSFER) return Category.TRANSFERS

        /* ---- Tier 2: built-in dictionary ---- */
        val dict = matchDictionary(
            txn.rawMerchant?.uppercase(),
            txn.merchantName?.uppercase(),
            vpaUpper,
        )
        if (dict != null) return dict

        /* ---- Tier 3: heuristics / fallback ---- */
        if (txn.paymentMode == PaymentMode.ATM) return Category.TRANSFERS

        // UPI transfer to a person/handle the dictionary doesn't know -> Transfers.
        if (txn.paymentMode == PaymentMode.UPI) return Category.TRANSFERS

        // NEFT/IMPS to something that looks like a person's name -> Transfers.
        val rawUpper = surfaces.firstOrNull()
        if ((txn.paymentMode == PaymentMode.NEFT || txn.paymentMode == PaymentMode.IMPS) &&
            rawUpper != null &&
            Regex("^[A-Z][A-Z .']+$").containsMatchIn(rawUpper)
        ) {
            return Category.TRANSFERS
        }

        return Category.UNCATEGORIZED
    }
}
