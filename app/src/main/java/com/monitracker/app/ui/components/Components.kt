package com.monitracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.ui.theme.CreditGreen
import com.monitracker.app.ui.theme.DebitRed
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val categoryEmojis = mapOf(
    "Food & Dining" to "🍔", "Transport" to "🚗", "Fuel" to "⛽", "Shopping" to "🛍️", "Entertainment" to "🎬",
    "Groceries" to "🛒", "Bills" to "🧾", "Utilities" to "💡", "Health & Pharmacy" to "🏥", "Trips" to "✈️",
    "Sports" to "🏅", "Investments & EMI" to "📈", "Transfers" to "🔄", "Other" to "📦", "Uncategorized" to "❓"
)

fun emojiFor(category: String): String = categoryEmojis[category] ?: "📦"

/** Distinct accent color per category, used for emoji chips and breakdown bars. */
private val categoryColors = mapOf(
    "Food & Dining" to Color(0xFFFF8A65),
    "Transport" to Color(0xFF4FC3F7),
    "Fuel" to Color(0xFFFF7043),
    "Shopping" to Color(0xFFBA68C8),
    "Entertainment" to Color(0xFFF06292),
    "Groceries" to Color(0xFF81C784),
    "Bills" to Color(0xFFFFD54F),
    "Utilities" to Color(0xFF4DB6AC),
    "Health & Pharmacy" to Color(0xFF4DD0E1),
    "Trips" to Color(0xFF7986CB),
    "Sports" to Color(0xFFFFB74D),
    "Investments & EMI" to Color(0xFF9575CD),
    "Transfers" to Color(0xFF90A4AE),
    "Other" to Color(0xFFA1887F),
    "Uncategorized" to Color(0xFF9E9E9E)
)

/** Return a color associated with a category (for UI chips/breaks). */
fun colorFor(category: String): Color = categoryColors[category] ?: Color(0xFF9E9E9E)

private val currencyFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}

/** Format amount in Indian currency format, e.g. ₹1,23,456.5 */
fun formatAmount(amount: Double): String {
    val sign = if (amount < 0) "-" else ""
    return sign + "₹" + currencyFormat.format(kotlin.math.abs(amount))
}

private val rowTimeFormat = DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.ENGLISH)

/** SMS delivery time (or the body-extracted time) shown on each row. */
private fun formatRowTime(epochMs: Long): String =
    Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(rowTimeFormat)

@Composable
fun CategoryBreakdownBar(
    category: String,
    total: Double,
    percentage: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .padding(bottom = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${emojiFor(category)}  $category",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatAmount(total),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(18.dp)
            )
        }
        LinearProgressIndicator(
            progress = (percentage / 100f).coerceIn(0f, 1f),
            color = colorFor(category),
            trackColor = colorFor(category).copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

private val listDateHeaderFormat = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)

/**
 * Date-grouped transaction rows shared by the Transactions list and the
 * category detail screen. Input is expected newest-first (as the DAO returns).
 */
fun LazyListScope.groupedTransactionItems(
    transactions: List<PaymentEntity>,
    highlightEnabled: Boolean,
    onToggleHighlight: (Long) -> Unit,
    onSelect: (Long) -> Unit
) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now()
    val grouped = transactions.groupBy {
        Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
    }
    grouped.forEach { (date, items) ->
        val header = when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(listDateHeaderFormat)
        }
        item(key = "header-$date") {
            Text(
                text = header,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(items.size, key = { items[it].id }) { index ->
            TransactionRow(
                payment = items[index],
                highlightEnabled = highlightEnabled,
                onToggleHighlight = { onToggleHighlight(items[index].id) },
                onClick = { onSelect(items[index].id) }
            )
        }
    }
}

/** Soft amber tint used on "reviewed" (highlighted) transaction cards. */
private val HighlightAmber = Color(0xFFFFC107)

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun TransactionRow(
    payment: PaymentEntity,
    modifier: Modifier = Modifier,
    highlightEnabled: Boolean = false,
    onToggleHighlight: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val isCredit = payment.type == "CREDIT" || payment.type == "REFUND"
    // Rows show the SMS message time (when the bank sent it), not the scan time.
    val timeMs = payment.smsDate ?: payment.timestamp
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            // Excluded-from-totals rows stay visible but faded, to signal
            // they no longer count toward the dashboard numbers.
            .alpha(if (payment.isExcluded) 0.45f else 1f),
        colors = CardDefaults.cardColors(
            containerColor = if (payment.isHighlighted) {
                // "Reviewed" rows carry a slightly different, warmer tint.
                HighlightAmber.copy(alpha = 0.30f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { if (highlightEnabled) menuExpanded = true }
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colorFor(payment.category).copy(alpha = 0.18f))
            ) {
                Text(emojiFor(payment.category), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = payment.vendor.ifBlank { "Unknown" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (payment.senderUnknown)
                        formatRowTime(timeMs) + "  ·  Unknown sender"
                    else
                        formatRowTime(timeMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (payment.senderUnknown) DebitRed.copy(alpha = 0.8f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = (if (isCredit) "+" else "-") + formatAmount(payment.amount),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (isCredit) CreditGreen else DebitRed
            )
        }
        if (highlightEnabled) {
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            if (payment.isHighlighted) "Remove highlight"
                            else "Highlight (mark reviewed)"
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onToggleHighlight()
                    }
                )
            }
        }
    }
}
