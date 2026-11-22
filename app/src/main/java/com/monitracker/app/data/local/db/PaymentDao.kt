package com.monitracker.app.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    /** Snapshot for backup export (not observed). */
    @Query("SELECT * FROM payments ORDER BY timestamp ASC, id ASC")
    suspend fun getAllOnce(): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getPaymentById(id: Long): PaymentEntity?

    @Query("SELECT * FROM payments WHERE id = :id")
    fun getPaymentByIdFlow(id: Long): Flow<PaymentEntity?>

    @Query("UPDATE payments SET sender = :sender WHERE smsRawHash = :hash AND sender = ''")
    suspend fun backfillSender(hash: Int, sender: String)

    @Query("UPDATE payments SET smsDate = :smsDate WHERE smsRawHash = :hash AND smsDate IS NULL")
    suspend fun backfillSmsDate(hash: Int, smsDate: Long)

    /** Repairs rows stored with a generic vendor (older parser versions). */
    @Query(
        "UPDATE payments SET vendor = :vendor WHERE smsRawHash = :hash " +
            "AND LOWER(vendor) IN ('unknown', 'bank')"
    )
    suspend fun refreshGenericVendor(hash: Int, vendor: String)

    @Query("SELECT * FROM payments ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentPayments(limit: Int = 5): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE vendor LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchPayments(query: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE type = :type ORDER BY timestamp DESC")
    fun getPaymentsByType(type: String): Flow<List<PaymentEntity>>

    @Query("SELECT SUM(amount) FROM payments WHERE type = 'DEBIT' AND isExcluded = 0 AND timestamp >= :from AND timestamp <= :to")
    suspend fun getTotalDebit(from: Long, to: Long): Double?

    @Query("SELECT SUM(amount) FROM payments WHERE type = 'CREDIT' AND isExcluded = 0 AND timestamp >= :from AND timestamp <= :to")
    suspend fun getTotalCredit(from: Long, to: Long): Double?

    @Query("SELECT category, SUM(amount) as total FROM payments WHERE type = 'DEBIT' AND isExcluded = 0 AND timestamp >= :from AND timestamp <= :to GROUP BY category ORDER BY total DESC")
    suspend fun getCategorySummary(from: Long, to: Long): List<CategoryTotal>

    @Query("SELECT category, SUM(amount) as total FROM payments WHERE type = 'CREDIT' AND isExcluded = 0 AND timestamp >= :from AND timestamp <= :to GROUP BY category ORDER BY total DESC")
    suspend fun getCreditCategorySummary(from: Long, to: Long): List<CategoryTotal>

    @Query("SELECT * FROM payments WHERE category = :category AND timestamp >= :from AND timestamp <= :to ORDER BY timestamp DESC")
    fun getPaymentsByCategory(category: String, from: Long, to: Long): Flow<List<PaymentEntity>>

    @Query("SELECT COUNT(*) FROM payments WHERE isExcluded = 0 AND timestamp >= :from AND timestamp <= :to")
    suspend fun getTransactionCount(from: Long, to: Long): Int

    @Query("UPDATE payments SET category = :category WHERE vendor LIKE '%' || :vendor || '%' AND (category = 'Uncategorized' OR category = '')")
    suspend fun updateCategoryByVendor(vendor: String, category: String): Int

    @Query("SELECT COUNT(*) FROM payments WHERE smsRawHash = :smsRawHash")
    suspend fun existsBySmsRawHash(smsRawHash: Int): Boolean

    @Query("SELECT * FROM payments WHERE smsRawHash = :smsRawHash")
    suspend fun getBySmsRawHash(smsRawHash: Int): List<PaymentEntity>

    @Query("DELETE FROM payments WHERE smsRawHash = :smsRawHash")
    suspend fun deleteBySmsRawHash(smsRawHash: Int): Int

    @Query("SELECT COUNT(*) FROM payments")
    suspend fun countAll(): Int

    /** Removes duplicate rows created by rescans in older builds: keeps the
     *  oldest row per identical SMS body hash. Returns rows deleted. */
    @Query("DELETE FROM payments WHERE id NOT IN (SELECT MIN(id) FROM payments GROUP BY smsRawHash)")
    suspend fun dedupeBySmsRawHash(): Int

    /** Rows written by older builds whose `notes` still holds the JSON blob
     *  of Monix fields (pending one-time backfill into real columns). */
    @Query("SELECT * FROM payments WHERE notes LIKE '\"vendor\"%'")
    suspend fun getNotesJsonCandidates(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Update
    suspend fun update(payment: PaymentEntity)

    @Delete
    suspend fun delete(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM payments")
    suspend fun deleteAllPayments()

    @Query("UPDATE payments SET isExcluded = :excluded WHERE id = :id")
    suspend fun setExcluded(id: Long, excluded: Boolean)

    /** Auto-exclusion repair: rows from unregistered senders are always
     *  excluded from totals; older builds stored them without the flag. */
    @Query("UPDATE payments SET isExcluded = 1 WHERE senderUnknown = 1 AND isExcluded = 0")
    suspend fun excludeUnknownSenders(): Int

    // --- Merchant-key majority voting (v8) -------------------------------

    /** Most-used vendor name among past transactions of this merchant
     *  (blank/"Unknown" rows don't vote — they carry no information). */
    @Query(
        "SELECT vendor FROM payments WHERE merchantKey = :key AND merchantKey != '' " +
            "AND vendor != '' AND vendor != 'Unknown' " +
            "GROUP BY vendor ORDER BY COUNT(*) DESC LIMIT 1"
    )
    suspend fun getMajorityVendor(key: String): String?

    /** Most-used category among past transactions of this merchant
     *  (Uncategorized rows don't vote — user never assigned them). */
    @Query(
        "SELECT category FROM payments WHERE merchantKey = :key AND merchantKey != '' " +
            "AND category != '' AND category != 'Uncategorized' " +
            "GROUP BY category ORDER BY COUNT(*) DESC LIMIT 1"
    )
    suspend fun getMajorityCategory(key: String): String?

    /** Past transactions sharing this merchant key (newest first), for the
     *  "apply to all past transactions?" preview dialog. */
    @Query(
        "SELECT * FROM payments WHERE merchantKey = :key AND merchantKey != '' " +
            "AND id != :excludeId ORDER BY timestamp DESC"
    )
    suspend fun getPastByMerchantKey(key: String, excludeId: Long): List<PaymentEntity>

    /** Apply a vendor + category edit to every past transaction of the same
     *  merchant (except the row the user is editing). Returns rows updated. */
    @Query(
        "UPDATE payments SET vendor = :vendor, category = :category " +
            "WHERE merchantKey = :key AND merchantKey != '' AND id != :excludeId"
    )
    suspend fun applyVendorCategoryToMerchantKey(
        key: String, vendor: String, category: String, excludeId: Long
    ): Int

    // --- "Reviewed" highlight (v10) ---------------------------------------

    /** Newest highlighted row, i.e. the frontier of the reviewed span. */
    @Query("SELECT * FROM payments WHERE isHighlighted = 1 ORDER BY timestamp DESC, id DESC LIMIT 1")
    suspend fun getLastHighlighted(): PaymentEntity?

    /** All row ids in chronological order — the span between two highlights
     *  is everything between their positions in this list. */
    @Query("SELECT id FROM payments ORDER BY timestamp ASC, id ASC")
    suspend fun getIdsByTimestampAsc(): List<Long>

    @Query("UPDATE payments SET isHighlighted = :highlighted WHERE id = :id")
    suspend fun setHighlighted(id: Long, highlighted: Boolean)

    @Query("UPDATE payments SET isHighlighted = 1 WHERE id IN (:ids)")
    suspend fun setHighlightedForIds(ids: List<Long>)

    @Query("UPDATE payments SET vendor = :vendor WHERE id = :id")
    suspend fun updateVendor(id: Long, vendor: String)

    @Query("UPDATE payments SET category = :category WHERE id = :id")
    suspend fun updateCategoryById(id: Long, category: String)

    @Query("UPDATE payments SET notes = :notes WHERE id = :id")
    suspend fun updateNotesById(id: Long, notes: String)

    @Query("SELECT COUNT(*) FROM payments WHERE vendor LIKE '%' || :vendor || '%' AND (category = 'Uncategorized' OR category = '') AND id != :excludeId")
    suspend fun countUncategorizedByVendor(vendor: String, excludeId: Long): Int
}

data class CategoryTotal(
    val category: String,
    val total: Double
)