package com.monitracker.app.ui.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monitracker.app.ui.components.colorFor
import com.monitracker.app.ui.components.emojiFor
import com.monitracker.app.ui.components.formatAmount
import com.monitracker.app.ui.theme.CreditGreen
import com.monitracker.app.ui.theme.DebitRed
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val fullDateTimeFormat = SimpleDateFormat("EEEE, dd MMM yyyy, hh:mm a", Locale.ENGLISH)
private val fullDateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.ENGLISH)

@Composable
fun TransactionDetailScreen(
    onBack: () -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel()
) {
    val payment by viewModel.payment.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val uncategorizedCount by viewModel.uncategorizedCount.collectAsStateWithLifecycle()

    // Not-found state (no early return inside a composable lambda — that
    // unbalances compose groups and corrupts the slot table on recompose).
    val p = payment
    if (p == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Transaction",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Transaction not found. It may have been deleted.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Top bar with back
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        val isCredit = p.type == "CREDIT"
        val amountColor = if (isCredit) CreditGreen else DebitRed

        // Header: emoji + vendor + amount
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colorFor(p.category).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emojiFor(p.category), style = MaterialTheme.typography.headlineMedium)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = p.vendor.ifBlank { "Unknown" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = (if (isCredit) "+" else "-") + formatAmount(p.amount),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }
        }

        // Static details card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Body-parsed dates may lack a time component (midnight).
                // In that case show the exact SMS delivery time instead.
                val calendar = Calendar.getInstance().apply { timeInMillis = p.timestamp }
                val hasTime = calendar.get(Calendar.HOUR_OF_DAY) != 0 ||
                    calendar.get(Calendar.MINUTE) != 0 ||
                    calendar.get(Calendar.SECOND) != 0
                val dateText = buildString {
                    append(
                        if (hasTime) fullDateTimeFormat.format(Date(p.timestamp))
                        else fullDateFormat.format(Date(p.timestamp))
                    )
                    if (!hasTime && p.smsDate != null) {
                        append("\nSMS received: ")
                        append(fullDateTimeFormat.format(Date(p.smsDate)))
                    }
                }
                DetailRow("Date & time", dateText)
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                )
                DetailRow("Payment method", p.paymentMethod.ifBlank { "Unknown" })
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                )
                DetailRow(
                    "Sender",
                    p.sender.ifBlank { "Not recorded" }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                )
                DetailRow("Transaction ID", "#${p.id}")
            }
        }

        // Editable fields
        Text(
            text = "Edit",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            var vendor by remember(p.id) { mutableStateOf(p.vendor) }
            var notes by remember(p.id) { mutableStateOf(p.notes) }
            var category by remember(p.id) {
                mutableStateOf(p.category.ifBlank { "Uncategorized" })
            }
            var applyToAll by remember(p.id) { mutableStateOf(false) }
            var confirmDelete by remember { mutableStateOf(false) }

            // Autosave: persist edits shortly after the last change instead of
            // requiring a Save button. applyToAll is a key too so checking it
            // applies the category immediately.
            LaunchedEffect(vendor, notes, category, applyToAll) {
                if (vendor != p.vendor || notes != p.notes ||
                    category != p.category || applyToAll
                ) {
                    delay(600)
                    viewModel.save(vendor, category, notes, applyToAll)
                    // One-shot: don't re-apply to the other transactions on
                    // the next unrelated edit.
                    applyToAll = false
                }
            }

            OutlinedTextField(
                value = vendor,
                onValueChange = { vendor = it },
                label = { Text("Vendor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            var expanded by remember { mutableStateOf(false) }
            CategoryDropdown(
                categories = categories.map { it.name },
                selected = category,
                expanded = expanded,
                onExpandedChange = { expanded = it },
                onSelect = { category = it; expanded = false }
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Exclude from totals",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = p.isExcluded, onCheckedChange = viewModel::setExcluded)
            }

            if (uncategorizedCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = applyToAll, onCheckedChange = { applyToAll = it })
                    Text(
                        text = "Also update $uncategorizedCount uncategorized transaction(s) from this vendor",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            OutlinedButton(
                onClick = { confirmDelete = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = DebitRed
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text("Delete", color = DebitRed)
            }

            if (confirmDelete) {
                AlertDialog(
                    onDismissRequest = { confirmDelete = false },
                    title = { Text("Delete transaction?") },
                    text = { Text("This will permanently remove the transaction from your history.") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmDelete = false
                            viewModel.delete()
                            onBack()
                        }) { Text("Delete", color = DebitRed) }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
                    }
                )
            }
        }

        // Original SMS section
        Text(
            text = "Original SMS",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "From: " + p.sender.ifBlank { "Not recorded" },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.text.selection.SelectionContainer {
                    Text(
                        text = p.smsRaw.ifBlank { "Message content not available" },
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
