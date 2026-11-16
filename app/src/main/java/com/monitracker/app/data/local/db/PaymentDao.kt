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

    @Query("SELECT COUNT(*) FROM payments")
    suspend fun countAll(): Int

    /** Removes duplicate rows created by rescans in older builds: keeps the
     *  oldest row per identical SMS body hash. Returns rows deleted. */
    @Query("DELETE FROM payments WHERE id NOT IN (SELECT MIN(id) FROM payments GROUP BY smsRawHash)")
    suspend fun dedupeBySmsRawHash(): Int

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

    @Query("UPDATE payments SET vendor = :vendor WHERE id = :id")
    suspend fun updateVendor(id: Long, vendor: String)

    @Query("SELECT COUNT(*) FROM payments WHERE vendor LIKE '%' || :vendor || '%' AND (category = 'Uncategorized' OR category = '') AND id != :excludeId")
    suspend fun countUncategorizedByVendor(vendor: String, excludeId: Long): Int
}

data class CategoryTotal(
    val category: String,
    val total: Double
)