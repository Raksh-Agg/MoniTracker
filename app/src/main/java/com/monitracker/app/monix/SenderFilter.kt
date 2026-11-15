/**
 * Stage 1 — TRAI / DLT Sender ID Gatekeeper.
 * Verbatim Kotlin port of src/parser/senderFilter.ts.
 *
 * Validates the Indian transactional header format `^[A-Z]{2}-[A-Z0-9]{6}$`
 * (e.g. AD-HDFCBK, VK-ICICIB, JM-SBIUPI) and resolves the 6-char entity suffix
 * against the registry in src/data/banks.json.
 *
 * Rejected immediately:
 *  - 10-digit (or longer) mobile-number senders
 *  - shortcodes / alpha senders without a transactional operator prefix
 */
package com.monitracker.app.monix

object SenderFilter {

    /** DLT header: 2-letter operator circle code, dash, 6-char entity code, optional short suffix (-S, -T, -D1). */
    private val TRAI_HEADER_RE = Regex("""^([A-Z]{2})-([A-Z0-9]{6})(?:-[A-Z0-9]{1,3})?$""")

    /** Mobile-number sender (SMS from a person, not a DLT header). */
    private val MOBILE_SENDER_RE = Regex("""^\+?\d{10,13}$""")

    data class SenderInfo(
        /** Sender exactly as received. */
        val raw: String,
        /** Uppercased 6-char entity code, e.g. "HDFCBK". */
        val suffix: String,
        /** Resolved institution name, or null when the suffix is not yet registered. */
        val institution: String?,
        /** Registry kind, or null (= 'unknown' in the TS original) for unregistered-but-valid headers. */
        val kind: InstitutionKind?,
    )

    data class SenderFilterResult(
        val pass: Boolean,
        val info: SenderInfo? = null,
        val reason: String? = null,
    )

    /**
     * Validate the sender header and resolve the institution.
     * Unknown 6-char suffixes on a valid header still pass (extensible registry);
     * they simply carry institution=null so downstream stages don't depend on it.
     */
    fun filterSender(sender: String): SenderFilterResult {
        val s = sender.trim().uppercase()

        if (MOBILE_SENDER_RE.containsMatchIn(s)) {
            return SenderFilterResult(false, reason = "personal mobile number sender \"$sender\" — never transactional")
        }

        val m = TRAI_HEADER_RE.matchEntire(s)
        if (m == null) {
            return SenderFilterResult(
                false,
                reason = "non-transactional sender id \"$sender\" — no DLT operator prefix (promo/service shortcode)",
            )
        }

        val suffix = m.groupValues[2]
        val entry = MonixBanks.lookupInstitution(suffix)
        return SenderFilterResult(
            true,
            SenderInfo(
                raw = sender,
                suffix = suffix,
                institution = entry?.name,
                kind = entry?.kind,
            ),
        )
    }
}
