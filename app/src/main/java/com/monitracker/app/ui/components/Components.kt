package com.monitracker.app.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.monitracker.app.data.local.db.PaymentEntity
import androidx.compose.ui.graphics.Color

val categoryEmojis = mapOf(
    "Food & Dining" to "🍔", "Transport & Fuel" to "🚗", "Shopping" to "🛍️", "Entertainment" to "🎬",
    "Groceries" to "🛒", "Bills & Utilities" to "💡", "Health & Pharmacy" to "🏥", "Trips" to "✈️",
    "Sports" to "🏅", "Investments & EMI" to "📈", "Transfers" to "🔄", "Other" to "📦", "Uncategorized" to "❓"
)

fun emojiFor(category: String): String = categoryEmojis[category] ?: "📦"

/** Format amount in Indian currency format. */
fun formatAmount(amount: Double): String = "₹" + amount

/** Return a color associated with a category (for UI chips/breaks). */
fun colorFor(category: String): Color = Color(0xFF009688)

@Composable
fun CategoryBreakdownBar(
    category: String,
    total: Double,
    percentage: Float,
    modifier: Modifier = Modifier
) {
    Text("$category: $total ($percentage%)", modifier = modifier)
}

@Composable
fun TransactionRow(
    payment: PaymentEntity,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Text("Txn ${payment.id}", modifier = modifier)
}