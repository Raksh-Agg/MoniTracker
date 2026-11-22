package com.monitracker.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PaymentEntity::class, CategoryEntity::class],
    version = 13,
    exportSchema = false
)
abstract class MoniTrackerDatabase : RoomDatabase() {
    abstract fun paymentDao(): PaymentDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: MoniTrackerDatabase? = null

        /** v12 splits "Bills & Utilities" into two categories:
         *   - "Utilities": electricity / water / gas / municipal taxes,
         *   - "Bills": telecom recharges, DTH, broadband, insurance, rent…
         *  Existing payments and learned merchant mappings are re-bucketed by
         *  merchant keywords (utility providers), everything else stays a bill.
         *  Monix's internal BILLS_AND_UTILITIES enum is untouched — the app
         *  boundary (SmsProcessor.appCategoryOf) performs this split for new
         *  messages, just like Transport/Fuel. */
        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val utilityKeywords = listOf(
                    "electric", "water", "piped gas", "gas bill", "gas", "municipal",
                    "property tax", "corporation tax", "bescom", "mseb", "msedcl",
                    "tneb", "bwssb", "torrent power", "adani electricity",
                    "adani power", "adani gas", "indraprastha gas", "igl",
                    "mahanagar gas", "mgl", "gail", "maintenance", "society"
                )
                val utilityPredicate: (String) -> String = { expr ->
                    utilityKeywords.joinToString(" OR ") { "$expr LIKE '%$it%'" }
                }
                val paymentsExpr =
                    "LOWER(COALESCE(vendor,'') || ' ' || COALESCE(rawMerchant,'') || ' ' || " +
                        "COALESCE(merchantName,'') || ' ' || COALESCE(upiVpa,''))"
                db.execSQL(
                    "UPDATE payments SET category = 'Utilities' WHERE category = 'Bills & Utilities' " +
                        "AND (" + utilityPredicate(paymentsExpr) + ")"
                )
                db.execSQL("UPDATE payments SET category = 'Bills' WHERE category = 'Bills & Utilities'")
                db.execSQL(
                    "UPDATE merchant_categories SET category = 'Utilities' " +
                        "WHERE category = 'Bills & Utilities' AND (" + utilityPredicate("LOWER(vendor)") + ")"
                )
                db.execSQL("UPDATE merchant_categories SET category = 'Bills' WHERE category = 'Bills & Utilities'")

                db.execSQL("DELETE FROM categories WHERE name = 'Bills & Utilities'")
                defaultCategories.forEachIndexed { index, (name, emoji) ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO categories (name, emoji, sortOrder) VALUES (?, ?, ?)",
                        arrayOf(name, emoji, index)
                    )
                    db.execSQL(
                        "UPDATE categories SET sortOrder = ? WHERE name = ?",
                        arrayOf(index, name)
                    )
                }
            }
        }

        /** v13 drops the `merchant_categories` table: it was write-only (the
         *  categorizer's real memory is the majority vote over `payments`),
         *  and no code reads it anymore. */
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS merchant_categories")
            }
        }

        /** The 15 canonical categories used across the app. */
        val defaultCategories = listOf(
            "Food & Dining" to "🍔", "Groceries" to "🛒", "Transport" to "🚗", "Fuel" to "⛽",
            "Trips" to "✈️", "Sports" to "🏅", "Shopping" to "🛍️",
            "Bills" to "🧾", "Utilities" to "💡", "Entertainment" to "🎬",
            "Health & Pharmacy" to "🏥",
            "Investments & EMI" to "📈", "Transfers" to "🔄", "Other" to "📦", "Uncategorized" to "❓"
        )

        fun getInstance(context: Context): MoniTrackerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoniTrackerDatabase::class.java,
                    "monitracker_db"
                )
                // No destructive fallback: a missing migration must fail loudly
                // instead of silently wiping the user's ledger. Only the paths
                // that exist in the wild are kept (v11+ → current).
                .addMigrations(MIGRATION_11_12, MIGRATION_12_13)
                .addCallback(SeedCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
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
