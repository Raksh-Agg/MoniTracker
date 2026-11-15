package com.monitracker.app.domain.usecase

import com.monitracker.app.data.local.db.MerchantCategoryDao
import com.monitracker.app.data.local.db.MerchantCategoryEntity

class AutoCategorizeUseCase(
    private val merchantCategoryDao: MerchantCategoryDao
) {
    // Expanded vendor-to-category mapping for Indian context
    private val vendorCategoryMap = mapOf(
        // Shopping
        "amazon" to "Shopping",
        "amzn" to "Shopping",
        "amazon.in" to "Shopping",
        "flipkart" to "Shopping",
        "flipkart.com" to "Shopping",
        "myntra" to "Shopping",
        "myntra.com" to "Shopping",
        "ajio" to "Shopping",
        "ajio.com" to "Shopping",
        "nykaa" to "Shopping",
        "croma" to "Shopping",
        "reliance digital" to "Shopping",

        // Food & Dining
        "zomato" to "Food",
        "swiggy" to "Food",
        "swiggy.com" to "Food",
        "foodpanda" to "Food",
        "ubereats" to "Food",
        "dominos" to "Food",
        "mcdonalds" to "Food",
        "kfc" to "Food",
        "restaurant" to "Food",
        "food" to "Food",
        "dining" to "Food",
        "catering" to "Food",

        // Travel
        "uber" to "Travel",
        "ola" to "Travel",
        "olacabs" to "Travel",
        "irctc" to "Travel",
        "irctc.co.in" to "Travel",
        "makemytrip" to "Travel",
        "makemytrip.com" to "Travel",
        "goibibo" to "Travel",
        "cleartrip" to "Travel",
        "redbus" to "Travel",
        "airline" to "Travel",
        "flight" to "Travel",
        "spicejet" to "Travel",
        "indigo" to "Travel",
        "goair" to "Travel",
        "vistara" to "Travel",

        // Entertainment
        "netflix" to "Entertainment",
        "spotify" to "Entertainment",
        "hotstar" to "Entertainment",
        "disney+ hotstar" to "Entertainment",
        "sonyliv" to "Entertainment",
        "zee5" to "Entertainment",
        "prime video" to "Entertainment",
        "youtube" to "Entertainment",
        "bookmyshow" to "Entertainment",
        "bookmyshow.com" to "Entertainment",
        "pvrcinemas" to "Entertainment",
        "inox" to "Entertainment",
        "multiplex" to "Entertainment",

        // Groceries
        "zepto" to "Groceries",
        "blinkit" to "Groceries",
        "grofers" to "Groceries",
        "bigbasket" to "Groceries",
        "bigbasket.com" to "Groceries",
        "jiomart" to "Groceries",
        "jio-mart" to "Groceries",
        "instamart" to "Groceries",
        "dmart" to "Groceries",
        "spencers" to "Groceries",

        // Recharge & Bills
        "paytm" to "Recharge",
        "google pay" to "Transfer",
        "gpay" to "Transfer",
        "phonepe" to "Transfer",
        "phone pe" to "Transfer",
        "upi" to "Transfer",
        "recharge" to "Recharge",
        "electricity" to "Utilities",
        "gas" to "Utilities",
        "water" to "Utilities",
        "broadband" to "Utilities",
        "internet" to "Utilities",
        "mobile" to "Recharge",
        "dth" to "Recharge",

        // Finance & Insurance
        "insurance" to "Insurance",
        "life insurance" to "Insurance",
        "health insurance" to "Insurance",
        // Bank names: SMS from banks are usually service charges, interest credits
        // or statement alerts - "Other" is safer than guessing a spend category.
        "bank" to "Other",
        "sbi" to "Other",
        "icici" to "Other",
        "hdfc" to "Other",
        "axis" to "Other",
        "kotak" to "Other",

        // Salary & Income
        "salary" to "Salary",
        "payroll" to "Salary",
        "income" to "Salary",

        // Investment
        "dividend" to "Investment",
        "mutual fund" to "Investment",
        "sip" to "Investment",
        "stock" to "Investment",
        "5paisa" to "Investment",
        "zerodha" to "Investment",

        // Transfer
        "transfer" to "Transfer",
        "amt transferred" to "Transfer",
    )

    suspend fun getCategory(vendor: String): String {
        val lowerVendor = vendor.lowercase()

        // First check database-learned categories
        val dbCategory = merchantCategoryDao.getCategoryForVendor(lowerVendor)
        if (dbCategory != null && dbCategory != "Uncategorized") return dbCategory

        // Check known vendor map
        for ((key, category) in vendorCategoryMap) {
            if (lowerVendor.contains(key)) return category
        }

        // Default fallback based on transaction type
        return if (lowerVendor.contains("salary") || lowerVendor.contains("income")) "Salary"
            else if (lowerVendor.contains("transfer") || lowerVendor.contains("upi")) "Transfer"
            else "Uncategorized"
    }

    suspend fun learnCategory(vendor: String, category: String) {
        val lowerVendor = vendor.lowercase()
        // Check if vendor already exists in DB
        val existing = merchantCategoryDao.getByVendor(lowerVendor)
        if (existing != null) {
            // Update existing entry - increment count and update category if needed
            merchantCategoryDao.updateCount(lowerVendor, category)
        } else {
            // Insert new vendor-category mapping
            merchantCategoryDao.upsert(
                MerchantCategoryEntity(vendor = lowerVendor, category = category)
            )
        }
    }

    // Get category with confidence score
    data class CategoryResult(
        val category: String,
        val confidence: Float
    )

    suspend fun getCategoryWithConfidence(vendor: String): CategoryResult {
        val lowerVendor = vendor.lowercase()
        val dbCategory = merchantCategoryDao.getCategoryForVendor(lowerVendor)
        if (dbCategory != null && dbCategory != "Uncategorized") {
            return CategoryResult(category = dbCategory, confidence = 0.9f)
        }

        // Check known map with partial matching
        var bestMatch: String? = null
        var bestMatchLength = 0

        for ((key, category) in vendorCategoryMap) {
            if (lowerVendor.contains(key) && key.length > bestMatchLength) {
                bestMatch = category
                bestMatchLength = key.length
            }
        }

        return if (bestMatch != null) {
            val confidence = (bestMatchLength / 20f).coerceIn(0.2f, 1f)
            CategoryResult(category = bestMatch, confidence = confidence)
        } else {
            CategoryResult(category = "Uncategorized", confidence = 0.1f)
        }
    }
}