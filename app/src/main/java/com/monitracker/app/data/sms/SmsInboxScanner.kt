package com.monitracker.app.data.sms

import android.content.Context
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Detailed result of an inbox scan so "0 found" is debuggable.
 * Note: unknown senders now appear (stored, excluded from totals) — there is
 * no longer a "skippedSender" filter. All messages that pass the Monix noise
 * filter are considered.
 */
data class ScanStats(
    /** Rows returned by the SMS query. */
    val rowsQueried: Int = 0,
    /** Dropped because the body was blank or shorter than 30 chars. */
    val skippedShort: Int = 0,
    /** Bodies kept for processing after the short-check above. */
    val considered: Int = 0,
    /** Already in the DB and already Monix-parsed (deduped). */
    val alreadyKnown: Int = 0,
    /** Could not be parsed as a payment (no amount + type pair found). */
    val notParseable: Int = 0,
    /** Threw while processing. */
    val failed: Int = 0,
    /** Newly inserted into the DB. */
    val inserted: Int = 0,
    /** Legacy (old-parser) rows replaced by a fresh Monix parse. */
    val replaced: Int = 0,
    /** Legacy rows deleted because Monix no longer parses their body. */
    val removed: Int = 0
) {
    override fun toString(): String =
        "$rowsQueried SMS checked · $considered considered · $inserted new," +
            " $replaced replaced, $removed removed" +
            " (dup: $alreadyKnown, unparsed: $notParseable, failed: $failed," +
            " skipped: $skippedShort short)"
}

class SmsInboxScanner(private val context: Context) {

    companion object {
        private const val TAG = "SmsInboxScanner"
    }

    /** @param reevaluate when true, existing rows are re-filtered through the
     *  current Monix engine: legacy (old-parser) rows are replaced or removed.
     *  Used by the manual "Rescan SMS inbox" button; launch-time scans leave
     *  existing rows alone. */
    suspend fun scanAll(reevaluate: Boolean = false): ScanStats = withContext(Dispatchers.IO) {
        val processor = SmsProcessor(context)
        var rows = 0
        var skippedShortCount = 0
        val bodies = mutableListOf<SmsProcessor.ScannedSms>()

        try {
            // Query the entire SMS provider, not just the Inbox folder -
            // some devices/apps store transaction SMS outside the Inbox.
            val uri = Telephony.Sms.CONTENT_URI
            val projection = arrayOf(
                Telephony.Sms.BODY,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.DATE
            )

            val cursor = context.contentResolver.query(
                uri, projection, null, null,
                "${Telephony.Sms.DATE} DESC"
            )

            cursor?.use { c ->
                while (c.moveToNext()) {
                    rows++
                    val body = c.getString(c.getColumnIndexOrThrow(Telephony.Sms.BODY)) ?: continue
                    val address = c.getString(c.getColumnIndexOrThrow(Telephony.Sms.ADDRESS))

                    if (body.length < 30) {
                        skippedShortCount++
                        continue
                    }

                    bodies.add(
                        SmsProcessor.ScannedSms(
                            body = body,
                            address = address,
                            date = c.getLong(c.getColumnIndexOrThrow(Telephony.Sms.DATE))
                        )
                    )
                    if (bodies.size >= 1000) break
                }
            }
            if (cursor == null) {
                Log.w(TAG, "SMS query returned null cursor (permission revoked?)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to scan SMS inbox", e)
        }

        val stats = if (reevaluate && bodies.isNotEmpty()) {
            val re = processor.reevaluateBatch(bodies)
            ScanStats(
                rowsQueried = rows,
                skippedShort = skippedShortCount,
                considered = bodies.size,
                alreadyKnown = re.keptFresh,
                notParseable = re.notParseable,
                failed = re.failed,
                inserted = re.insertedNew,
                replaced = re.replacedLegacy,
                removed = re.removedLegacy
            )
        } else {
            val diag = if (bodies.isEmpty()) {
                SmsProcessor.DiagStats(0, 0, 0, 0, emptyList())
            } else {
                processor.diagnoseBatch(bodies)
            }

            // Log a few samples of bodies that matched the keyword filters but
            // could not be parsed - these are the parser-improvement candidates.
            diag.unparseableSamples.forEach { sample ->
                Log.i(TAG, "Unparsed sample: $sample")
            }

            ScanStats(
                rowsQueried = rows,
                skippedShort = skippedShortCount,
                considered = bodies.size,
                alreadyKnown = diag.alreadyKnown,
                notParseable = diag.notParseable,
                failed = diag.failed,
                inserted = diag.inserted
            )
        }
        Log.i(TAG, "Scan complete: $stats")
        stats
    }
}