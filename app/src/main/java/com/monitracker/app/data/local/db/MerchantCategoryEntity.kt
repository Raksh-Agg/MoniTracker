package com.monitracker.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "merchant_categories")
data class MerchantCategoryEntity(
    @PrimaryKey
    val vendor: String,
    val category: String = "Uncategorized",
    val count: Int = 1
)
