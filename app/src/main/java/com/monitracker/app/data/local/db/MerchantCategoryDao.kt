package com.monitracker.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MerchantCategoryDao {
    @Query("SELECT * FROM merchant_categories ORDER BY count DESC")
    fun getAll(): Flow<List<MerchantCategoryEntity>>

    @Query("SELECT * FROM merchant_categories ORDER BY count DESC")
    suspend fun getAllOnce(): List<MerchantCategoryEntity>

    @Query("DELETE FROM merchant_categories")
    suspend fun deleteAll()

    @Query("SELECT * FROM merchant_categories WHERE vendor = :vendor LIMIT 1")
    suspend fun getByVendor(vendor: String): MerchantCategoryEntity?

    @Query("SELECT category FROM merchant_categories WHERE vendor = :vendor LIMIT 1")
    suspend fun getCategoryForVendor(vendor: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(merchantCategory: MerchantCategoryEntity)

    @Query("UPDATE merchant_categories SET count = count + 1, category = :category WHERE vendor = :vendor")
    suspend fun updateCount(vendor: String, category: String)
}
