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

    suspend fun countUncategorizedByVendor(vendor: String, excludeId: Long): Int =
        paymentDao.countUncategorizedByVendor(vendor, excludeId)
}
