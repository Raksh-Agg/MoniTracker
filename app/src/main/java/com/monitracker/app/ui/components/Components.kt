val categoryEmojis = mapOf(
    "Food & Dining" to "🍔", "Transport & Fuel" to "🚗", "Shopping" to "🛍️", "Entertainment" to "🎬",
    "Groceries" to "🛒", "Bills & Utilities" to "💡", "Health & Pharmacy" to "🏥", "Trips" to "✈️",
    "Sports" to "🏅", "Investments & EMI" to "📈", "Transfers" to "🔄", "Other" to "📦", "Uncategorized" to "❓"
)

fun emojiFor(category: String): String = categoryEmojis[category] ?: "📦"