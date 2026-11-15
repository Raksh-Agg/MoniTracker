package com.monitracker.app.domain.model

enum class TransactionType { DEBIT, CREDIT }

data class Payment(
    val id: Long = 0,
    val vendor: String = "",
    val amount: Double = 0.0,
    val type: TransactionType = TransactionType.DEBIT,
    val category: String = "Uncategorized",
    val timestamp: Long = System.currentTimeMillis(),
    val smsRaw: String = "",
    val paymentMethod: String = "",
    val notes: String = ""
)

data class MerchantCategory(
    val vendor: String,
    val category: String,
    val count: Int = 1
)

data class MonthlySummary(
    val totalDebit: Double = 0.0,
    val totalCredit: Double = 0.0,
    val transactionCount: Int = 0
)

data class CategorySummary(
    val category: String,
    val total: Double,
    val percentage: Float
)
