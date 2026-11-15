package com.monitracker.app.data.repository

import com.monitracker.app.data.local.db.MerchantCategoryDao
import com.monitracker.app.data.local.db.MerchantCategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val merchantCategoryDao: MerchantCategoryDao) {

    fun getAll(): Flow<List<MerchantCategoryEntity>> = merchantCategoryDao.getAll()

    suspend fun getByVendor(vendor: String): MerchantCategoryEntity? =
        merchantCategoryDao.getByVendor(vendor)

    suspend fun getCategoryForVendor(vendor: String): String? =
        merchantCategoryDao.getCategoryForVendor(vendor)

    suspend fun upsert(merchantCategory: MerchantCategoryEntity) =
        merchantCategoryDao.upsert(merchantCategory)
}
