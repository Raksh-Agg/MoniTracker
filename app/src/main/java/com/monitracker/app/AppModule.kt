package com.monitracker.app

import android.content.Context
import com.monitracker.app.data.local.db.MoniTrackerDatabase
import com.monitracker.app.data.repository.CategoryRepository
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.domain.usecase.AutoCategorizeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MoniTrackerDatabase {
        return MoniTrackerDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun providePaymentDao(database: MoniTrackerDatabase) = database.paymentDao()

    @Provides
    @Singleton
    fun provideMerchantCategoryDao(database: MoniTrackerDatabase) = database.merchantCategoryDao()

    @Provides
    @Singleton
    fun provideCategoryDao(database: MoniTrackerDatabase) = database.categoryDao()

    @Provides
    @Singleton
    fun providePaymentRepository(paymentDao: com.monitracker.app.data.local.db.PaymentDao): PaymentRepository {
        return PaymentRepository(paymentDao)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        merchantCategoryDao: com.monitracker.app.data.local.db.MerchantCategoryDao
    ): CategoryRepository {
        return CategoryRepository(merchantCategoryDao)
    }

    @Provides
    @Singleton
    fun provideAutoCategorizeUseCase(
        merchantCategoryDao: com.monitracker.app.data.local.db.MerchantCategoryDao
    ): AutoCategorizeUseCase {
        return AutoCategorizeUseCase(merchantCategoryDao)
    }
}
