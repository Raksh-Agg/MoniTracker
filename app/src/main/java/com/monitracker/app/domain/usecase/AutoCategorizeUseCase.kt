package com.monitracker.app.domain.usecase

import com.monitracker.app.data.local.db.MerchantCategoryDao
import com.monitracker.app.data.local.db.MerchantCategoryEntity

class AutoCategorizeUseCase(
    private val merchantCategoryDao: MerchantCategoryDao
) {
    // Expanded vendor-to-category mapping for Indian context.
    // Values use ONLY the 15 canonical app categories.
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
        "zomato" to "Food & Dining",
        "swiggy" to "Food & Dining",
        "swiggy.com" to "Food & Dining",
        "foodpanda" to "Food & Dining",
        "ubereats" to "Food & Dining",
        "dominos" to "Food & Dining",
        "mcdonalds" to "Food & Dining",
        "kfc" to "Food & Dining",
        "restaurant" to "Food & Dining",
        "food" to "Food & Dining",
        "dining" to "Food & Dining",
        "catering" to "Food & Dining",

        // Local transport (cabs, autos, metro)
        "uber" to "Transport",
        "ola" to "Transport",
        "olacabs" to "Transport",
        "rapido" to "Transport",
        "metro" to "Transport",

        // Fuel stations
        "petrol" to "Fuel",
        "fuel" to "Fuel",
        "diesel" to "Fuel",
        "indianoil" to "Fuel",
        "indian oil" to "Fuel",
        "hp petrol" to "Fuel",
        "hpcl" to "Fuel",
        "bharat petroleum" to "Fuel",
        "bpcl" to "Fuel",
        "shell" to "Fuel",

        // Trips (flights, trains, buses, hotels)
        "irctc" to "Trips",
        "irctc.co.in" to "Trips",
        "makemytrip" to "Trips",
        "makemytrip.com" to "Trips",
        "goibibo" to "Trips",
        "cleartrip" to "Trips",
        "redbus" to "Trips",
        "abhibus" to "Trips",
        "ixigo" to "Trips",
        "airline" to "Trips",
        "flight" to "Trips",
        "spicejet" to "Trips",
        "indigo" to "Trips",
        "goair" to "Trips",
        "vistara" to "Trips",
        "oyo" to "Trips",
        "airbnb" to "Trips",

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

        // Utility bills (electricity, water, gas, municipal taxes)
        "electricity" to "Utilities",
        "electric" to "Utilities",
        "water" to "Utilities",
        "gas" to "Utilities",
        "piped gas" to "Utilities",
        "municipal" to "Utilities",
        "property tax" to "Utilities",
        "bescom" to "Utilities",
        "mseb" to "Utilities",
        "tneb" to "Utilities",
        "bwssb" to "Utilities",
        "maintenance" to "Utilities",
        "society" to "Utilities",

        // Bills (recharges, DTH, broadband, telecom)
        "recharge" to "Bills",
        "broadband" to "Bills",
        "internet" to "Bills",
        "mobile" to "Bills",
        "dth" to "Bills",
        "bill pay" to "Bills",
        "airtel" to "Bills",
        "jio" to "Bills",
        "vodafone" to "Bills",
        "postpaid" to "Bills",
        "landline" to "Bills",
        "tata sky" to "Bills",
        "tata play" to "Bills",
        "dish tv" to "Bills",
        "insurance" to "Bills",
        "life insurance" to "Bills",
        "health insurance" to "Bills",
        "house rent" to "Bills",
        "rent payment" to "Bills",
        "landlord" to "Bills",

        // Financial commitments
        "emi" to "Investments & EMI",
        "loan" to "Investments & EMI",
        "dividend" to "Investments & EMI",
        "mutual fund" to "Investments & EMI",
        "sip" to "Investments & EMI",
        "stock" to "Investments & EMI",
        "5paisa" to "Investments & EMI",
        "zerodha" to "Investments & EMI",
        "groww" to "Investments & EMI",
        "upstox" to "Investments & EMI",

        // Bank names: SMS from banks are usually service charges, interest credits
        // or statement alerts - "Other" is safer than guessing a spend category.
        "bank" to "Other",
        "sbi" to "Other",
        "icici" to "Other",
        "hdfc" to "Other",
        "axis" to "Other",
        "kotak" to "Other",

        // Income has no dedicated category — bucket under Other.
        "salary" to "Other",
        "payroll" to "Other",
        "income" to "Other",

        // Person-to-person / account movements
        "google pay" to "Transfers",
        "gpay" to "Transfers",
        "phonepe" to "Transfers",
        "phone pe" to "Transfers",
        "upi" to "Transfers",
        "transfer" to "Transfers",
        "amt transferred" to "Transfers",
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
        return if (lowerVendor.contains("salary") || lowerVendor.contains("income")) "Other"
            else if (lowerVendor.contains("transfer") || lowerVendor.contains("upi")) "Transfers"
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
