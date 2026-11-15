/**
 * Stage 2 — Non-Transaction & Noise Discarder.
 * Verbatim Kotlin port of src/parser/noiseFilter.ts.
 *
 * Ordered keyword rules run BEFORE any extraction. First match => message is
 * dropped (parseSMS returns null). Each rule may declare an `unless` guard for
 * legit transactions whose wording collides with the noise keywords
 * (e.g. "Refund ... for failed transaction credited ...").
 */
package com.monitracker.app.monix

object NoiseFilter {

    data class NoiseRule(
        val reason: String,
        val pattern: Regex,
        /** If this pattern also matches, the rule is skipped. */
        val unless: Regex? = null,
    )

    val NOISE_RULES: List<NoiseRule> = listOf(
        NoiseRule(
            reason = "OTP / verification code",
            pattern = Regex("""\b(?:otp|one[\s-]?time[\s-]?password|verification\s+code|security\s+code|pass\s?code)\b""", RegexOption.IGNORE_CASE),
        ),
        NoiseRule(
            reason = "failed / declined / reversed transaction",
            pattern = Regex("""\b(?:declined|failed|failure|unsuccessful|could\s+not\s+be\s+processed|was\s+not\s+successful|has\s+been\s+rejected|timed?\s+out)\b""", RegexOption.IGNORE_CASE),
            // Refund confirmations often mention the original failure — keep those.
            unless = Regex("""\brefund\b[\s\S]*\bcredited\b|\bcredited\b[\s\S]*\brefund\b""", RegexOption.IGNORE_CASE),
        ),
        NoiseRule(
            reason = "payment request / collect mandate / upcoming auto-debit notice",
            pattern = Regex("""\b(?:has\s+requested\s+money|collect\s+request|mandate\s+created|upcoming\s+emi|will\s+be\s+debited|e-?mandate|autopay\s+(?:mandate|created|registered)|auto\s+debit\s+(?:mandate|registration)|to\s+approve\s+(?:the\s+)?(?:request|mandate|collect))\b""", RegexOption.IGNORE_CASE),
            // Executed auto-pay debits say "successfully debited ... via UPI AutoPay mandate" — keep those.
            unless = Regex("""\b(?:successfully\s+debited|debited\s+with)\b""", RegexOption.IGNORE_CASE),
        ),
        NoiseRule(
            reason = "credit card statement summary / due reminder",
            pattern = Regex("""\b(?:total\s+amount\s+due|minimum\s+amount\s+due|minimum\s+due|statement\s+generated|payment\s+due\s+date|due\s+date\s+(?:is|for)|credit\s+card\s+bill\s+(?:of|is|due)|outstanding\s+(?:amount|balance)\s+is)\b""", RegexOption.IGNORE_CASE),
        ),
        NoiseRule(
            reason = "promotional / loan offer",
            pattern = Regex("""\b(?:pre[\s-]?approved|eligible\s+for\s+(?:a\s+)?(?:personal\s+|pre[\s-]?)?loan|apply\s+now|cashback\s+offer|limited\s+time\s+offer|click\s+here|unsubscribe|congratulations|lucky\s+draw|you\s+have\s+won)\b""", RegexOption.IGNORE_CASE),
        ),
        NoiseRule(
            reason = "refund promise / merchant refund notification (money not moved yet)",
            pattern = Regex("""\brefund\b[\s\S]*\b(?:initiated|is\s+being\s+processed|will\s+be\s+credited|shall\s+reflect|will\s+reflect|is\s+in\s+progress)\b""", RegexOption.IGNORE_CASE),
            // Actual refund credits from the bank/wallet assert the money landed — keep those.
            unless = Regex("""\b(?:credited|reflected)\s+(?:in|to)\s+your\s+(?:account|card|wallet|credit\s+card)\b""", RegexOption.IGNORE_CASE),
        ),
    )

    data class NoiseResult(
        val noise: Boolean,
        val reason: String? = null,
    )

    /** Run the body through ordered noise rules; first hit drops the message. */
    fun isNoise(body: String): NoiseResult {
        for (rule in NOISE_RULES) {
            if (rule.pattern.containsMatchIn(body)) {
                if (rule.unless?.containsMatchIn(body) == true) continue
                return NoiseResult(true, rule.reason)
            }
        }
        return NoiseResult(false)
    }
}
