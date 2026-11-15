package com.monitracker.app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.monitracker.app.domain.model.TransactionType

@Entity(
    tableName = "payments",
    indices = [Index("smsRawHash"), Index("timestamp")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vendor: String = "",
    val amount: Double = 0.0,
    val type: String = TransactionType.DEBIT.name,
    val category: String = "Uncategorized",
    val timestamp: Long = System.currentTimeMillis(),
    val smsRaw: String = "",
    val smsRawHash: Int = 0,
    val sender: String = "",
    /** When the SMS was actually delivered by the provider (exact time). */
    val smsDate: Long? = null,
    val paymentMethod: String = "",
    val notes: String = "",
    val isExcluded: Boolean = false
)