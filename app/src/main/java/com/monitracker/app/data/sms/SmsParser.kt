package com.monitracker.app.data.sms

import com.monitracker.app.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class ParsedSms(
    val vendor: String,
    val amount: Double,
    val type: TransactionType,
    /** Parsed from the SMS body text, or null if the body has no date. */
    val timestamp: Long?,
    val paymentMethod: String,
    val rawText: String
)

class SmsParser {

    private val dateFormats = listOf(
        "dd-MMM-yy", "dd/MM/yyyy", "yyyy-MM-dd", "dd-MM-yyyy",
        "dd MMM yyyy", "MMM dd, yyyy", "dd-MMM-yyyy",
        "dd MM yyyy", "yyyy/MM/dd", "dd/MM/yy"
    )

    private val currencySymbols = listOf("₹", "Rs.", "Rs", "INR", "rs")
    private val badVendorWords = setOf(
        "dispute", "call", "sms", "block", "rs", "inr", "date", "time",
        "ref", "ref no", "transaction", "account", "balance", "available",
        "total", "info", "help", "contact", "toll", "free", "charge",
        "fee", "tax", "gst", "service", "support", "care", "otp",
        "alert", "notification", "update", "response", "reply", "stop",
        "unsubscribe", "registered", "linked", "valid", "expir",
        "kindly", "please", "click", "visit", "log", "login",
        "web", "app", "download", "rate", "point", "reward",
        "cashback", "offer", "deal", "promo", "wallet", "bank",
        "emi", "installment", "minimum", "due", "outstanding"
    )

    fun parse(body: String): ParsedSms? {
        val text = body.lowercase()

        val isDebit = text.contains("debited") || text.contains("debit") ||
            text.contains("spent") || text.contains("paid") ||
            text.contains("payment") || text.contains("withdrawn") ||
            text.contains("debited") || text.contains("charge")
        val isCredit = text.contains("credited") || text.contains("credit") ||
            text.contains("deposited") || text.contains("received") ||
            text.contains("refund") || text.contains("transferred") ||
            text.contains("credited")

        if (!isDebit && !isCredit) return null

        val type = if (isDebit) TransactionType.DEBIT else TransactionType.CREDIT

        val amount = extractAmount(text) ?: return null
        val vendor = extractVendor(text, body)
        val timestamp = extractTimestamp(body)
        val method = extractPaymentMethod(text)

        return ParsedSms(
            vendor = vendor,
            amount = amount,
            type = type,
            timestamp = timestamp,
            paymentMethod = method,
            rawText = body
        )
    }

    private fun extractAmount(text: String): Double? {
        // Enhanced patterns for Indian currency format
        val patterns = listOf(
            // ₹ symbol followed by amount
            Regex("₹\\s*([\\d,]+(?:\\.\\d{1,2})?)"),
            // "Rs." or "Rs" or "rps" followed by amount
            Regex("rs[.\\s]?\\s*([\\d,]+(?:\\.\\d{1,2})?)"),
            // "INR" followed by amount
            Regex("inr\\s*([\\d,]+(?:\\.\\d{1,2})?)"),
            // "amount" followed by value
            Regex("amount[\\s:]+([\\d,]+(?:\\.\\d{1,2})?)"),
            // Generic amount pattern at end of text
            Regex("([\\d,]+(?:\\.\\d{1,2})?)\\s*(?:rupees|paisa)?\\s*$"),
            // Amount with comma separators
            Regex("₹([\\d,]+)"),
            Regex("rs([\\d,]+)"),
            Regex("inr([\\d,]+)")
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null) {
                val amountStr = match.groupValues[1].replace(",", "")
                try {
                    val amount = amountStr.toDouble()
                    // Sanity check: amount should be reasonable (>= 10 rupees, <= 10 lakhs)
                    if (amount >= 10 && amount <= 1000000) return amount
                } catch (e: NumberFormatException) {
                    continue
                }
            }
        }

        // Try to find any number pattern that could be an amount
        val amountOnly = Regex("[\\d,]+(?:\\.\\d{1,2})?").findAll(text)
        for (match in amountOnly) {
            val candidate = match.value.replace(",", "").toDoubleOrNull()
            if (candidate != null && candidate >= 10 && candidate <= 1000000) return candidate
        }

        return null
    }

    private fun extractVendor(text: String, body: String): String {
        // Known Indian vendors with keywords. Deliberately excludes bank
        // names (icici/sbi/hdfc...) - the sending bank is not the merchant;
        // the actual payee/payer is extracted from the message below.
        val knownVendors = listOf(
            "ATM" to listOf("withdrawn from atm"),
            "Amazon" to listOf("amazon", "amzn", "amazon.in"),
            "Flipkart" to listOf("flipkart", "flipkart.com"),
            "Myntra" to listOf("myntra", "myntra.com"),
            "Ajio" to listOf("ajio", "ajio.com"),
            "Zomato" to listOf("zomato", "zomatfood"),
            "Swiggy" to listOf("swiggy", "swiggy.com"),
            "Uber" to listOf("uber"),
            "Ola" to listOf("ola", "olacabs"),
            "Netflix" to listOf("netflix"),
            "Spotify" to listOf("spotify"),
            "Hotstar" to listOf("hotstar", "disney+ hotstar"),
            "Amazon Prime" to listOf("amazon prime", "prime"),
            "Hotstar Premium" to listOf("hotstar premium"),
            "Zepto" to listOf("zepto"),
            "Blinkit" to listOf("blinkit", "grofers"),
            "Bigbasket" to listOf("bigbasket", "bigbasket.com"),
            "JioMart" to listOf("jiomart", "jio mart"),
            "Instamart" to listOf("instamart"),
            "Nestle" to listOf("nestle"),
            "IRCTC" to listOf("irctc", "irctc.co.in"),
            "Makemytrip" to listOf("makemytrip", "makemytrip.com"),
            "BookMyShow" to listOf("bookmyshow", "bookmy show", "bookmyshow.com"),
            "Paytm" to listOf("paytm"),
            "PhonePe" to listOf("phonepe", "phone pe", "phonepe.com"),
            "Google Pay" to listOf("google pay", "googlepay", "gpay"),
            "Amazon Pay" to listOf("amazon pay"),
            "Electricity" to listOf("electricity"),
            "Gas" to listOf("gas", "cylinder"),
            "Broadband" to listOf("broadband", "wifi", "internet"),
            "Recharge" to listOf("recharge"),
            "Insurance" to listOf("insurance"),
            "Rent" to listOf("rent", "lease"),
            "Hotel" to listOf("hotel", "trivago", "goibibo", "oyo", "agoda"),
            "Restaurant" to listOf("restaurant", "dining"),
            "Groceries" to listOf("grocery", "mart"),
            "Pharmacy" to listOf("pharmacy", "medicine", "drugs"),
            "Healthcare" to listOf("healthcare", "hospital", "clinic"),
            "Education" to listOf("education", "college", "university", "school"),
            "Travel" to listOf("travel", "trip", "flight", "airline"),
            "Fuel" to listOf("fuel", "petrol", "diesel", "indian oil", "indianoil", "iocl", "hpcl", "bpcl", "shell"),
            "Parking" to listOf("parking"),
            "Maintenance" to listOf("maintenance"),
            "Subscription" to listOf("subscription", "subscr", "autopay", "renew"),
            "EMI" to listOf("emi", "installment")
        )

        /** Maps a raw name to its canonical brand if it matches one. */
        fun canonicalize(candidate: String): String {
            val lower = candidate.lowercase()
            return knownVendors.firstOrNull { (_, keywords) ->
                keywords.any { lower.contains(it) }
            }?.first ?: candidate
        }

        /** Rejects junk candidates: too short, contains digits or bad words. */
        fun isValidName(candidate: String): Boolean =
            candidate.length > 2 && !candidate.any { it.isDigit() } &&
                badVendorWords.none { candidate.contains(it, ignoreCase = true) }

        // 1. Indian bank narration: "; PAYEE/PAYER NAME credited" - the most
        //    reliable carrier of the actual counterparty (ICICI/HDFC style).
        //    Matched against the original body so the name keeps its casing.
        val creditedMatch =
            Regex(";\\s*([a-zA-Z\\s]{1,40}?)\\s+credited", RegexOption.IGNORE_CASE).find(body)
        if (creditedMatch != null) {
            val candidate = creditedMatch.groupValues[1].trim()
            if (isValidName(candidate)) return canonicalize(candidate)
        }

        // 2. "to/from X" references (UPI payee, beneficiary, gateway name).
        val refPattern = Regex(
            "(?:to|from|for|by)\\s+([a-zA-Z][a-zA-Z\\s]{1,30}?)(?:\\.|\\s+on|\\s+ref|\\s+at|\\s+UPI|\\s+via|$)",
            RegexOption.IGNORE_CASE
        )
        val refMatch = refPattern.find(body)
        if (refMatch != null) {
            val candidate = refMatch.groupValues[1].trim()
            if (isValidName(candidate) &&
                candidate.let { c -> setOf("your", "the").none { c.startsWith(it, ignoreCase = true) } }
            ) {
                return canonicalize(candidate)
            }
        }

        // 3. Known vendors by keyword in the message text.
        for ((name, keywords) in knownVendors) {
            if (keywords.any { text.contains(it) }) return name
        }

        // 4. UPI VPA handle: payee@bank
        val upiMatch = Regex("([a-zA-Z][a-zA-Z0-9._-]{1,24})@([a-zA-Z0-9.-]+)").find(text)
        if (upiMatch != null) {
            val handle = upiMatch.groupValues[1]
            return handle.replaceFirstChar { it.uppercase() }
        }

        // 5. Capitalized word sequences in the ORIGINAL body (text is lowercased).
        val wordPattern = Regex("[A-Z][a-zA-Z\\s]{2,30}[A-Z]")
        val words = wordPattern.findAll(body).map { it.value.trim() }.filter { candidate ->
            candidate.length > 2 && !candidate.any { it.isDigit() } &&
                badVendorWords.none { w -> candidate.contains(w, ignoreCase = true) }
        }
        if (words.count() > 0) {
            // Return the most likely vendor (longest meaningful word)
            return words.sortedByDescending { it.length }.first().replaceFirstChar { it.uppercase() }
        }

        return "Unknown"
    }

    private fun extractTimestamp(body: String): Long? {
        val datePattern = Regex(
            "(\\d{1,2}[-/]\\w{3}[-/]\\d{2,4}|\\d{4}[-/]\\d{1,2}[-/]\\d{1,2}|" +
                "\\d{1,2}[-/]\\d{1,2}[-/]\\d{4}|\\d{1,2}\\s+\\w{3}\\s+\\d{4}|" +
                "\\w{3}\\s+\\d{1,2},\\s+\\d{4})"
        )
        val dateMatch = datePattern.find(body) ?: return null
        val parsedDate = parseDate(dateMatch.groupValues[1]) ?: return null

        // Look for a time of day shortly after the date, e.g. "09:41 PM",
        // "21:45:07" or "21:45:39 IST" - Indian bank SMS carry it right
        // after the date when the exact time is known.
        val tailStart = dateMatch.range.last + 1
        val tail = body.substring(tailStart, minOf(body.length, tailStart + 45))
        val timeMatch = Regex("(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\s*(AM|PM|am|pm)?").find(tail)
            ?: return parsedDate.time

        val hour = timeMatch.groupValues[1].toIntOrNull() ?: return parsedDate.time
        val minute = timeMatch.groupValues[2].toIntOrNull() ?: return parsedDate.time
        val second = timeMatch.groupValues[3].ifEmpty { "0" }.toIntOrNull() ?: 0
        val meridiem = timeMatch.groupValues[4].uppercase(Locale.ENGLISH)

        val hour24 = when {
            meridiem == "PM" && hour in 1..11 -> hour + 12
            meridiem == "AM" && hour == 12 -> 0
            hour in 0..23 -> hour
            else -> return parsedDate.time
        }
        if (minute !in 0..59 || second !in 0..59) return parsedDate.time

        val calendar = Calendar.getInstance(Locale.ENGLISH)
        calendar.time = parsedDate
        calendar.set(Calendar.HOUR_OF_DAY, hour24)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, second)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun parseDate(dateStr: String): Date? {
        for (fmt in dateFormats) {
            try {
                val sdf = SimpleDateFormat(fmt, Locale.ENGLISH)
                sdf.isLenient = false
                val parsedDate = sdf.parse(dateStr)
                if (parsedDate != null) return parsedDate
            } catch (_: Exception) {
                continue
            }
        }
        return null
    }

    private fun extractPaymentMethod(text: String): String {
        return when {
            text.contains("google pay") || text.contains("gpay") || text.contains("googlepay") -> "Google Pay"
            text.contains("phonepe") || text.contains("phone pe") -> "PhonePe"
            text.contains("paytm") -> "Paytm"
            text.contains("upi") -> "UPI"
            text.contains("neft") -> "NEFT"
            text.contains("impsi") || text.contains("imps") -> "IMPS"
            text.contains("rtgs") -> "RTGS"
            text.contains("card") || text.contains("pos") -> "Card"
            text.contains("cheque") || text.contains("check") -> "Cheque"
            text.contains("cash") -> "Cash"
            else -> "Unknown"
        }
    }
}