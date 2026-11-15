package com.monitracker.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [PaymentEntity::class, CategoryEntity::class, MerchantCategoryEntity::class],
    version = 6,
    exportSchema = false
)
abstract class MoniTrackerDatabase : RoomDatabase() {
    abstract fun paymentDao(): PaymentDao
    abstract fun merchantCategoryDao(): MerchantCategoryDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: MoniTrackerDatabase? = null

        /** Adds the SMS sender column without wiping existing transactions. */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payments ADD COLUMN sender TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Adds the SMS delivery timestamp column without wiping existing transactions. */
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payments ADD COLUMN smsDate INTEGER")
            }
        }

        fun getInstance(context: Context): MoniTrackerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoniTrackerDatabase::class.java,
                    "monitracker_db"
                )
                .fallbackToDestructiveMigration()
                .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
                .addCallback(SeedCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val defaultCategories = listOf(
                    "Food & Dining" to "🍔", "Transport & Fuel" to "🚗", "Shopping" to "🛍️",
                    "Entertainment" to "🎬", "Groceries" to "🛒", "Bills & Utilities" to "💡",
                    "Health & Pharmacy" to "🏥", "Trips" to "✈️", "Sports" to "🏅",
                    "Investments & EMI" to "📈", "Transfers" to "🔄", "Other" to "📦", "Uncategorized" to "❓"
                )
                defaultCategories.forEachIndexed { index, (name, emoji) ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO categories (name, emoji, sortOrder) VALUES (?, ?, ?)",
                        arrayOf(name, emoji, index)
                    )
                }
            }
        }
    }
}