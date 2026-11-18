package com.monitracker.app.data.repository

import com.monitracker.app.data.local.db.CategoryTotal
import com.monitracker.app.data.local.db.PaymentDao
import com.monitracker.app.data.local.db.PaymentEntity
import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val paymentDao: PaymentDao) {

    fun getAllPayments(): Flow<List<PaymentEntity>> = paymentDao.getAllPayments()

    fun getRecentPayments(limit: Int = 5): Flow<List<PaymentEntity>> =
        paymentDao.getRecentPayments(limit)

    suspend fun getPaymentById(id: Long): PaymentEntity? = paymentDao.getPaymentById(id)

    fun getPaymentByIdFlow(id: Long): Flow<PaymentEntity?> = paymentDao.getPaymentByIdFlow(id)

    fun searchPayments(query: String): Flow<List<PaymentEntity>> =
        paymentDao.searchPayments(query)

    fun getPaymentsByType(type: String): Flow<List<PaymentEntity>> =
        paymentDao.getPaymentsByType(type)

    suspend fun getTotalDebit(from: Long, to: Long): Double =
        paymentDao.getTotalDebit(from, to) ?: 0.0

    suspend fun getTotalCredit(from: Long, to: Long): Double =
        paymentDao.getTotalCredit(from, to) ?: 0.0

    suspend fun getCategorySummary(from: Long, to: Long): List<CategoryTotal> =
        paymentDao.getCategorySummary(from, to)

    suspend fun getCreditCategorySummary(from: Long, to: Long): List<CategoryTotal> =
        paymentDao.getCreditCategorySummary(from, to)

    fun getPaymentsByCategory(category: String, from: Long, to: Long): Flow<List<PaymentEntity>> =
        paymentDao.getPaymentsByCategory(category, from, to)

    suspend fun getTransactionCount(from: Long, to: Long): Int =
        paymentDao.getTransactionCount(from, to)

    suspend fun insert(payment: PaymentEntity): Long = paymentDao.insert(payment)

    suspend fun update(payment: PaymentEntity) = paymentDao.update(payment)

    suspend fun deleteById(id: Long) = paymentDao.deleteById(id)

    suspend fun deleteAllPayments() = paymentDao.deleteAllPayments()

    suspend fun updateCategoryByVendor(vendor: String, category: String): Int =
        paymentDao.updateCategoryByVendor(vendor, category)

    suspend fun setExcluded(id: Long, excluded: Boolean) =
        paymentDao.setExcluded(id, excluded)

    suspend fun updateVendor(id: Long, vendor: String) =
        paymentDao.updateVendor(id, vendor)

    suspend fun updateCategoryById(id: Long, category: String) =
        paymentDao.updateCategoryById(id, category)

    suspend fun updateNotesById(id: Long, notes: String) =
        paymentDao.updateNotesById(id, notes)

    suspend fun countUncategorizedByVendor(vendor: String, excludeId: Long): Int =
        paymentDao.countUncategorizedByVendor(vendor, excludeId)

    /** Majority-voted vendor name among this merchant's past transactions. */
    suspend fun getMajorityVendor(merchantKey: String): String? =
        paymentDao.getMajorityVendor(merchantKey)

    /** Majority-voted category among this merchant's past transactions. */
    suspend fun getMajorityCategory(merchantKey: String): String? =
        paymentDao.getMajorityCategory(merchantKey)

    /** Past transactions of the same merchant (for the preview dialog). */
    suspend fun getPastByMerchantKey(merchantKey: String, excludeId: Long): List<PaymentEntity> =
        paymentDao.getPastByMerchantKey(merchantKey, excludeId)

    /** Apply vendor+category to all past transactions of the same merchant. */
    suspend fun applyVendorCategoryToMerchantKey(
        merchantKey: String, vendor: String, category: String, excludeId: Long
    ): Int = paymentDao.applyVendorCategoryToMerchantKey(merchantKey, vendor, category, excludeId)

    /**
     * "Reviewed" highlight toggle.
     *  - Row already highlighted → un-highlight just that row (individual
     *    de-highlight of entries inside the covered span).
     *  - Row not highlighted → highlight it AND everything between it and the
     *    newest previously-highlighted row (the reviewed frontier). With no
     *    prior highlight, only this row is marked.
     */
    suspend fun toggleHighlight(id: Long) {
        val target = paymentDao.getPaymentById(id) ?: return
        if (target.isHighlighted) {
            paymentDao.setHighlighted(id, false)
            return
        }
        val frontier = paymentDao.getLastHighlighted()
        if (frontier == null || frontier.id == id) {
            paymentDao.setHighlighted(id, true)
            return
        }
        val ordered = paymentDao.getIdsByTimestampAsc()
        val i = ordered.indexOf(id)
        val j = ordered.indexOf(frontier.id)
        if (i < 0 || j < 0) {
            paymentDao.setHighlighted(id, true)
            return
        }
        paymentDao.setHighlightedForIds(ordered.subList(minOf(i, j), maxOf(i, j) + 1))
    }
}
