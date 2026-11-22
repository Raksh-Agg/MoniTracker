package com.monitracker.app.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.monitracker.app.data.AppPreferences
import com.monitracker.app.data.local.db.CategoryEntity
import com.monitracker.app.data.local.db.MerchantCategoryEntity
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.local.db.PaymentEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Full JSON export/import of the app's user data: every transaction (all
 * columns, including notes, excluded/highlight flags and merchant keys), the
 * category list and the learned merchant mappings, plus app settings.
 *
 * Android wipes app-private storage on uninstall; this file (written wherever
 * the user picks via the system file picker) is what survives a reinstall.
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: MoniTrackerDatabase,
    private val appPreferences: AppPreferences
) {
    data class BackupStats(val payments: Int, val categories: Int)

    // --- Export -----------------------------------------------------------

    suspend fun exportTo(uri: Uri): BackupStats = withContext(Dispatchers.IO) {
        val payments = database.paymentDao().getAllOnce()
        val categories = database.categoryDao().getAllOnce()
        val merchants = database.merchantCategoryDao().getAllOnce()

        val root = JSONObject().apply {
            put("format", FORMAT)
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("highlightEnabled", appPreferences.highlightEnabled.value)
            put("categories", JSONArray().apply {
                categories.forEach { c ->
                    put(JSONObject().apply {
                        put("name", c.name)
                        put("emoji", c.emoji)
                        put("sortOrder", c.sortOrder)
                    })
                }
            })
            put("merchantCategories", JSONArray().apply {
                merchants.forEach { m ->
                    put(JSONObject().apply {
                        put("vendor", m.vendor)
                        put("category", m.category)
                        put("count", m.count)
                    })
                }
            })
            put("payments", JSONArray().apply {
                payments.forEach { p -> put(paymentJson(p)) }
            })
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(root.toString(2).toByteArray(Charsets.UTF_8))
        } ?: error("Could not open the selected file for writing")

        BackupStats(payments.size, categories.size)
    }

    // --- Import -----------------------------------------------------------

    /** Restores a backup over the current data (the caller confirms first). */
    suspend fun importFrom(uri: Uri): BackupStats = withContext(Dispatchers.IO) {
        val text = context.contentResolver.openInputStream(uri)?.use {
            it.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("Could not open the selected file")

        val root = JSONObject(text)
        require(root.optString("format") == FORMAT) { "Not a MoniTracker backup file" }

        val payments = buildList {
            val arr = root.optJSONArray("payments") ?: JSONArray()
            for (i in 0 until arr.length()) add(paymentFromJson(arr.getJSONObject(i)))
        }
        val categories = buildList {
            val arr = root.optJSONArray("categories") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    CategoryEntity(
                        name = o.optString("name"),
                        emoji = o.optString("emoji", "📦"),
                        sortOrder = o.optInt("sortOrder", 999)
                    )
                )
            }
        }
        val merchants = buildList {
            val arr = root.optJSONArray("merchantCategories") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    MerchantCategoryEntity(
                        vendor = o.optString("vendor"),
                        category = o.optString("category", "Uncategorized"),
                        count = o.optInt("count", 1)
                    )
                )
            }
        }
        val highlightEnabled = root.optBoolean("highlightEnabled", false)

        database.withTransaction {
            val paymentDao = database.paymentDao()
            val categoryDao = database.categoryDao()
            val merchantDao = database.merchantCategoryDao()

            paymentDao.deleteAllPayments()
            categoryDao.deleteAll()
            merchantDao.deleteAll()

            categories.filter { it.name.isNotBlank() }.forEach { categoryDao.insert(it) }
            // Backups from older versions may miss categories added since;
            // always ensure the canonical set exists.
            MoniTrackerDatabase.defaultCategories.forEachIndexed { index, (name, emoji) ->
                categoryDao.insertIgnore(
                    CategoryEntity(name = name, emoji = emoji, sortOrder = index)
                )
            }
            merchants.filter { it.vendor.isNotBlank() }.forEach { merchantDao.upsert(it) }
            // id = 0: Room assigns fresh ids, so restoring never collides.
            payments.forEach { paymentDao.insert(it) }
        }
        appPreferences.setHighlightEnabled(highlightEnabled)

        BackupStats(payments.size, categories.size)
    }

    // --- JSON helpers -----------------------------------------------------

    private fun paymentJson(p: PaymentEntity) = JSONObject().apply {
        put("vendor", p.vendor)
        put("amount", p.amount)
        put("type", p.type)
        put("category", p.category)
        put("timestamp", p.timestamp)
        put("smsRaw", p.smsRaw)
        put("smsRawHash", p.smsRawHash)
        put("sender", p.sender)
        putNullable("smsDate", p.smsDate)
        put("paymentMethod", p.paymentMethod)
        put("notes", p.notes)
        put("isExcluded", p.isExcluded)
        putNullable("institution", p.institution)
        put("accountMask", p.accountMask)
        putNullable("rawMerchant", p.rawMerchant)
        putNullable("merchantName", p.merchantName)
        putNullable("upiVpa", p.upiVpa)
        putNullable("referenceId", p.referenceId)
        putNullable("availableBalance", p.availableBalance)
        put("isSelfTransfer", p.isSelfTransfer)
        put("isReversed", p.isReversed)
        putNullable("reversesTxnId", p.reversesTxnId)
        put("senderUnknown", p.senderUnknown)
        put("confidence", p.confidence)
        put("txnId", p.txnId)
        put("merchantKey", p.merchantKey)
        put("isHighlighted", p.isHighlighted)
    }

    private fun paymentFromJson(o: JSONObject) = PaymentEntity(
        // id deliberately left 0 — the restored rows get new ids.
        vendor = o.optString("vendor", ""),
        amount = o.optDouble("amount", 0.0),
        type = o.optString("type", "DEBIT"),
        category = o.optString("category", "Uncategorized"),
        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
        smsRaw = o.optString("smsRaw", ""),
        smsRawHash = o.optInt("smsRawHash", 0),
        sender = o.optString("sender", ""),
        smsDate = o.optNullableLong("smsDate"),
        paymentMethod = o.optString("paymentMethod", ""),
        notes = o.optString("notes", ""),
        isExcluded = o.optBoolean("isExcluded", false),
        institution = o.optNullableString("institution"),
        accountMask = o.optString("accountMask", ""),
        rawMerchant = o.optNullableString("rawMerchant"),
        merchantName = o.optNullableString("merchantName"),
        upiVpa = o.optNullableString("upiVpa"),
        referenceId = o.optNullableString("referenceId"),
        availableBalance = o.optNullableDouble("availableBalance"),
        isSelfTransfer = o.optBoolean("isSelfTransfer", false),
        isReversed = o.optBoolean("isReversed", false),
        reversesTxnId = o.optNullableString("reversesTxnId"),
        senderUnknown = o.optBoolean("senderUnknown", false),
        confidence = o.optDouble("confidence", 0.5),
        txnId = o.optString("txnId", ""),
        merchantKey = o.optString("merchantKey", ""),
        isHighlighted = o.optBoolean("isHighlighted", false)
    )

    private fun JSONObject.putNullable(name: String, value: Any?) {
        put(name, value ?: JSONObject.NULL)
    }

    private fun JSONObject.optNullableString(name: String): String? =
        if (!has(name) || isNull(name)) null else optString(name)

    private fun JSONObject.optNullableLong(name: String): Long? =
        if (!has(name) || isNull(name)) null else optLong(name)

    private fun JSONObject.optNullableDouble(name: String): Double? =
        if (!has(name) || isNull(name)) null else optDouble(name)

    private companion object {
        const val FORMAT = "monitracker-backup"
    }
}
