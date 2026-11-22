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
    version = 12,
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

        /** v7 adds the Monix-extracted SMS fields as real columns (previously
         *  crammed into `notes` as JSON). Non-destructive: existing
         *  transactions are kept; backfill from the old notes JSON happens in
         *  Kotlin at first launch (SmsProcessor.backfillFromNotes).
         *
         *  Also normalizes categories to the 13 canonical set: old-parser
         *  category names are remapped on existing rows and the categories
         *  table is pruned to exactly those 13. */
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payments ADD COLUMN institution TEXT")
                db.execSQL("ALTER TABLE payments ADD COLUMN accountMask TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE payments ADD COLUMN rawMerchant TEXT")
                db.execSQL("ALTER TABLE payments ADD COLUMN merchantName TEXT")
                db.execSQL("ALTER TABLE payments ADD COLUMN upiVpa TEXT")
                db.execSQL("ALTER TABLE payments ADD COLUMN referenceId TEXT")
                db.execSQL("ALTER TABLE payments ADD COLUMN availableBalance REAL")
                db.execSQL("ALTER TABLE payments ADD COLUMN isSelfTransfer INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE payments ADD COLUMN isReversed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE payments ADD COLUMN reversesTxnId TEXT")
                db.execSQL("ALTER TABLE payments ADD COLUMN senderUnknown INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE payments ADD COLUMN confidence REAL NOT NULL DEFAULT 0.5")
                db.execSQL("ALTER TABLE payments ADD COLUMN txnId TEXT NOT NULL DEFAULT ''")

                // --- Category normalization (payments rows) ---
                db.execSQL("UPDATE payments SET category = 'Food & Dining' WHERE category = 'Food'")
                db.execSQL("UPDATE payments SET category = 'Transport & Fuel' WHERE category = 'Travel'")
                db.execSQL("UPDATE payments SET category = 'Bills & Utilities' WHERE category IN ('Utilities', 'Bills', 'Recharge', 'Subscriptions')")
                db.execSQL("UPDATE payments SET category = 'Transfers' WHERE category = 'Transfer'")
                db.execSQL("UPDATE payments SET category = 'Investments & EMI' WHERE category IN ('Investment', 'Insurance')")
                db.execSQL("UPDATE payments SET category = 'Other' WHERE category IN ('Rent', 'Salary', 'Education')")
                db.execSQL("UPDATE payments SET category = 'Uncategorized' WHERE category = '' OR category IS NULL")

                // --- Categories table: keep exactly the 13 canonical rows ---
                defaultCategories.forEachIndexed { index, (name, emoji) ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO categories (name, emoji, sortOrder) VALUES (?, ?, ?)",
                        arrayOf(name, emoji, index)
                    )
                }
                val names = defaultCategories.joinToString(", ") { "'" + it.first + "'" }
                db.execSQL("DELETE FROM categories WHERE name NOT IN ($names)")
            }
        }

        /** v8 adds the per-merchant key used for majority voting across a
         *  merchant's past transactions (vendor/category autofill). The key is
         *  the UPI VPA when present, else the raw merchant, else the normalized
         *  merchant name; "" means "no merchant address" (never voted). */
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payments ADD COLUMN merchantKey TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "UPDATE payments SET merchantKey = CASE\n" +
                        "  WHEN upiVpa IS NOT NULL AND TRIM(upiVpa) != '' THEN LOWER(TRIM(upiVpa))\n" +
                        "  WHEN rawMerchant IS NOT NULL AND TRIM(rawMerchant) != '' THEN LOWER(TRIM(rawMerchant))\n" +
                        "  WHEN merchantName IS NOT NULL AND TRIM(merchantName) != '' THEN LOWER(TRIM(merchantName))\n" +
                        "  ELSE '' END"
                )
            }
        }

        /** v9 splits "Transport & Fuel" into two categories: fuel-station
         *  merchants (petrol/diesel/HP/IOCL/Shell/…) become "Fuel"; everything
         *  else (cabs, metro, tolls…) becomes "Transport". Applied to payments
         *  rows and learned merchant mappings; categories table pruned to 14. */
        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val fuelLike = listOf("fuel", "petrol", "diesel", "indian oil", "indianoil",
                    "hpcl", "bharat petroleum", "bpcl", "shell", "hp petrol")
                val fuelPredicate: (expr: String) -> String = { expr ->
                    fuelLike.joinToString(" OR ") { "$expr LIKE '%$it%'" }
                }
                val paymentsExpr =
                    "LOWER(COALESCE(vendor,'') || ' ' || COALESCE(rawMerchant,'') || ' ' || " +
                        "COALESCE(merchantName,'') || ' ' || COALESCE(upiVpa,''))"
                db.execSQL(
                    "UPDATE payments SET category = 'Fuel' WHERE category = 'Transport & Fuel' " +
                        "AND (" + fuelPredicate(paymentsExpr) + ")"
                )
                db.execSQL("UPDATE payments SET category = 'Transport' WHERE category = 'Transport & Fuel'")
                db.execSQL(
                    "UPDATE merchant_categories SET category = 'Fuel' " +
                        "WHERE category = 'Transport & Fuel' AND (" + fuelPredicate("LOWER(vendor)") + ")"
                )
                db.execSQL("UPDATE merchant_categories SET category = 'Transport' WHERE category = 'Transport & Fuel'")

                defaultCategories.forEachIndexed { index, (name, emoji) ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO categories (name, emoji, sortOrder) VALUES (?, ?, ?)",
                        arrayOf(name, emoji, index)
                    )
                }
                val names = defaultCategories.joinToString(", ") { "'" + it.first + "'" }
                db.execSQL("DELETE FROM categories WHERE name NOT IN ($names)")
            }
        }

        /** v10 adds the "reviewed" highlight flag: the user long-presses a
         *  transaction to mark it (and everything since the last highlight)
         *  as covered. Feature is toggleable in Settings; the flag column
         *  exists regardless so toggling never needs a migration. */
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payments ADD COLUMN isHighlighted INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** v11 repairs duplicate categories: earlier schemas had no unique
         *  index on categories.name, so the INSERT OR IGNORE seeding in the
         *  v7 and v9 migrations inserted the defaults again each time
         *  (OR IGNORE only deduplicates on a constraint). Dedupes keeping the
         *  oldest row per name, adds the unique index, and restores the
         *  canonical emoji/sort order for the default categories. */
        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // One row per name — keep the oldest.
                db.execSQL(
                    "DELETE FROM categories WHERE id NOT IN " +
                        "(SELECT MIN(id) FROM categories GROUP BY name)"
                )
                // The point of the fix: future seeds can no longer duplicate.
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_categories_name ON categories(name)")
                defaultCategories.forEachIndexed { index, (name, emoji) ->
                    db.execSQL(
                        "UPDATE categories SET emoji = ?, sortOrder = ? WHERE name = ?",
                        arrayOf(emoji, index, name)
                    )
                    db.execSQL(
                        "INSERT OR IGNORE INTO categories (name, emoji, sortOrder) VALUES (?, ?, ?)",
                        arrayOf(name, emoji, index)
                    )
                }
            }
        }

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
                // instead of silently wiping the user's ledger. Every version
                // path (4→5→…→12) is covered above.
                .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)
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