/**
 * Stage 4 — Self-Transfer & Duplicate Reconciliation.
 * Verbatim Kotlin port of src/parser/reconciler.ts.
 *
 * Pure functions over caller-owned state (LedgerContext.recentTransactions).
 *
 * Rules:
 *  1. Duplicates (return null): the exact same message from the same sender
 *     at the same timestamp — i.e. identical id. Anything else (same amount,
 *     same account, even the same RRN in different wording) is kept, since
 *     banks send genuinely distinct alerts that share those attributes.
 *  2. Self-transfers (flag, keep): opposite legs of equal amount with different
 *     account masks within the 10-minute window, or opposite legs sharing an
 *     RRN (any distance). Both legs get isSelfTransfer=true; the previously
 *     stored leg is flipped in place since the caller owns those objects.
 *  3. Refunds / reversals (flag, keep): a REFUND of the same amount back to
 *     the same account cancels the earlier debit in place — the original gets
 *     isReversed=true and the refund records reversesTxnId.
 */
package com.monitracker.app.monix

object Reconciler {

    /** Internal transfer legs settle within ~10 minutes. */
    const val SELF_TRANSFER_WINDOW_MS: Long = 10 * 60 * 1000L

    /** Refunds/reversals credit back to the source account within ~3 days. */
    const val REFUND_WINDOW_MS: Long = 72 * 60 * 60 * 1000L

    private val OUTGOING: Set<TxnType> = setOf(TxnType.DEBIT, TxnType.TRANSFER)
    private val INCOMING: Set<TxnType> = setOf(TxnType.CREDIT, TxnType.REFUND)

    data class ReconcileResult(
        val transaction: ParsedTransaction?,
        val reason: String,
    )

    private fun isOpposite(a: TxnType, b: TxnType): Boolean =
        (a in OUTGOING && b in INCOMING) || (a in INCOMING && b in OUTGOING)

    private fun sameRef(a: ParsedTransaction, b: ParsedTransaction): Boolean =
        a.referenceId != null && b.referenceId != null && a.referenceId == b.referenceId

    private fun maskOf(t: ParsedTransaction): String? =
        t.account?.mask?.takeIf { it.isNotEmpty() }

    /**
     * Reconcile a freshly extracted transaction against the caller's ledger.
     * Mutates only the transaction objects themselves (flags), never the context.
     */
    fun reconcile(txn: ParsedTransaction, context: LedgerContext): ReconcileResult {
        val recents = context.recentTransactions

        /* ---- Rule 1: duplicate suppression ----
         * The id hashes sender + exact body + timestamp, so equal ids mean the very
         * same message was delivered twice at the same time. Nothing else counts. */
        for (prev in recents) {
            if (prev.id == txn.id) {
                return ReconcileResult(
                    transaction = null,
                    reason = "duplicate of ${prev.id} (exact same message at same time)",
                )
            }
        }

        /* ---- Rule 2: self-transfer pairing ---- */
        for (prev in recents) {
            if (prev.amount != txn.amount) continue
            if (!isOpposite(txn.type, prev.type)) continue

            val rrnMatch = sameRef(txn, prev)
            val withinWindow = Math.abs(txn.timestamp - prev.timestamp) <= SELF_TRANSFER_WINDOW_MS
            val prevMask = maskOf(prev)
            val curMask = maskOf(txn)
            val differentAccounts = prevMask == null || curMask == null || prevMask != curMask

            if (rrnMatch || (withinWindow && differentAccounts)) {
                prev.isSelfTransfer = true
                txn.isSelfTransfer = true
                return ReconcileResult(
                    transaction = txn,
                    reason = "self-transfer paired with ${prev.id}${if (rrnMatch) " via shared RRN" else ""}",
                )
            }
        }

        /* ---- Rule 3: refund / reversal pairing ----
         * A REFUND entry cancels the earlier outgoing transaction it reverses:
         * same amount, same account mask, within the settle window. The original
         * is flagged in place (isReversed=true) and the refund carries the link. */
        if (txn.type == TxnType.REFUND) {
            for (prev in recents) {
                if (prev.type != TxnType.DEBIT && prev.type != TxnType.TRANSFER) continue
                if (prev.isReversed) continue // already cancelled by another refund
                if (prev.amount != txn.amount) continue

                val prevMask = maskOf(prev)
                val curMask = maskOf(txn)
                if (prevMask == null || curMask == null || prevMask != curMask) continue
                if (Math.abs(txn.timestamp - prev.timestamp) > REFUND_WINDOW_MS) continue

                prev.isReversed = true
                txn.reversesTxnId = prev.id
                return ReconcileResult(
                    transaction = txn,
                    reason = "reverses ${prev.id} (same amount + account within settle window)",
                )
            }
        }

        return ReconcileResult(transaction = txn, reason = "unique transaction")
    }
}
