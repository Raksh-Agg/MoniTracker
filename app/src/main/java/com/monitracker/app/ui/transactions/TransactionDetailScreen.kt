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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monitracker.app.ui.components.MoniSecondaryButton
import com.monitracker.app.ui.components.MoniTextButton
import com.monitracker.app.ui.components.colorFor
import com.monitracker.app.ui.components.emojiFor
import com.monitracker.app.ui.components.formatAmount
import com.monitracker.app.ui.theme.CreditGreen
import com.monitracker.app.ui.theme.DebitRed
import com.monitracker.app.ui.theme.MutedStone
import com.monitracker.app.ui.theme.PaleChampagne
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val fullDateTimeFormat = SimpleDateFormat("EEE, dd MMM yyyy, hh:mm a", Locale.ENGLISH)
private val fullDateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH)
/** Compact time+amount preview used in the "apply to past transactions" dialog. */
private val rowPreviewFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)

@Composable
fun TransactionDetailScreen(
    onBack: () -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel()
) {
    val payment by viewModel.payment.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val pastTransactions by viewModel.pastTransactions.collectAsStateWithLifecycle()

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
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PaleChampagne
                    )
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
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = PaleChampagne
                )
            }
            Text(
                text = "Transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        val isCredit = p.type == "CREDIT" || p.type == "REFUND"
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
                // Centered date/time header — no label, distinct color.
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                DetailRow("Payment method", p.paymentMethod.ifBlank { "Unknown" })
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                DetailRow(
                    "Sender",
                    p.sender.ifBlank { "Not recorded" }
                )

                // Monix-extracted SMS fields — shown when the message had them.
                if (!p.institution.isNullOrBlank()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Bank / institution", p.institution)
                }
                if (!p.merchantName.isNullOrBlank() && p.merchantName != p.vendor) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Merchant (matched)", p.merchantName)
                }
                if (!p.rawMerchant.isNullOrBlank() && p.rawMerchant != p.vendor) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Merchant (from SMS)", p.rawMerchant)
                }
                if (!p.upiVpa.isNullOrBlank()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("UPI VPA", p.upiVpa)
                }
                if (p.availableBalance != null) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Balance after txn", formatAmount(p.availableBalance))
                }
                if (p.isSelfTransfer) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Self transfer", "Yes (internal movement)")
                }
                if (p.isReversed) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Reversed by refund", "Yes")
                }
                if (p.senderUnknown) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    DetailRow("Sender status", "Unregistered (excluded from totals)")
                }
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
            var confirmDelete by remember { mutableStateOf(false) }

            // Pending "apply to past transactions?" request: holds the exact
            // vendor+category pair to spread. Null = no dialog.
            var applyRequest by remember(p.id) { mutableStateOf<Pair<String, String>?>(null) }

            val focusManager = LocalFocusManager.current
            var vendorWasFocused by remember(p.id) { mutableStateOf(false) }
            // Vendor commits ONLY when the user finishes typing: the Tick
            // (Done) key on the keyboard, or when focus leaves the field.
            // Mid-typing autosave kept popping the "apply to past?" dialog
            // after every keystroke burst — that's gone now.
            fun commitVendor() {
                val clean = vendor.trim()
                if (clean == p.vendor) return
                if (clean.isEmpty()) {
                    vendor = p.vendor
                    return
                }
                viewModel.saveVendor(clean)
                if (pastTransactions.isNotEmpty()) {
                    applyRequest = clean to p.category
                }
            }

            // Notes keep autosave (no dialog is ever raised for them).
            LaunchedEffect(notes) {
                if (notes != p.notes) {
                    delay(600)
                    viewModel.saveNotes(notes)
                }
            }

            OutlinedTextField(
                value = vendor,
                onValueChange = { vendor = it },
                label = { Text("Vendor") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { state ->
                        // Leaving the field (tap-away, Done key, another field)
                        // commits the vendor name.
                        if (vendorWasFocused && !state.isFocused) commitVendor()
                        vendorWasFocused = state.isFocused
                    }
            )
            Spacer(modifier = Modifier.height(8.dp))

            var expanded by remember { mutableStateOf(false) }
            CategoryDropdown(
                categories = categories.map { it.name },
                selected = p.category.ifBlank { "Uncategorized" },
                expanded = expanded,
                onExpandedChange = { expanded = it },
                onSelect = {
                    expanded = false
                    viewModel.saveCategory(it)
                    if (pastTransactions.isNotEmpty()) {
                        applyRequest = p.vendor to it
                    }
                }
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
                    text = if (p.senderUnknown)
                        "Exclude from totals (unregistered sender — always excluded)"
                    else "Exclude from totals",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = p.isExcluded || p.senderUnknown,
                    onCheckedChange = viewModel::setExcluded,
                    // Unregistered senders are enforced-excluded; the switch
                    // is locked so the flag and the totals stay consistent.
                    enabled = !p.senderUnknown
                )
            }

            val pendingApply = applyRequest
            if (pendingApply != null) {
                val past = pastTransactions
                AlertDialog(
                    onDismissRequest = { applyRequest = null },
                    title = { Text("Change past transactions too?") },
                    text = {
                        Column {
                            Text(
                                text = "You changed the vendor/category of this transaction. " +
                                    "${past.size} past transaction(s) share this merchant address:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Brief preview: time + amount per past transaction.
                            past.take(6).forEach { row ->
                                Text(
                                    text = rowPreviewFormat.format(java.util.Date(row.smsDate ?: row.timestamp)) +
                                        "  ·  " + formatAmount(row.amount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (past.size > 6) {
                                Text(
                                    text = "…and ${past.size - 6} more",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    confirmButton = {
                        MoniTextButton(onClick = {
                            applyRequest = null
                            viewModel.applyToAllPast(pendingApply.first, pendingApply.second)
                        }) { Text("Update all ${past.size}") }
                    },
                    dismissButton = {
                        MoniTextButton(
                            onClick = { applyRequest = null },
                            contentColor = MutedStone
                        ) {
                            Text("Only this one")
                        }
                    }
                )
            }

            MoniSecondaryButton(
                onClick = { confirmDelete = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentColor = DebitRed,
                borderColor = DebitRed.copy(alpha = 0.45f)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = DebitRed
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text("Delete")
            }

            if (confirmDelete) {
                AlertDialog(
                    onDismissRequest = { confirmDelete = false },
                    title = { Text("Delete transaction?") },
                    text = { Text("This will permanently remove the transaction from your history.") },
                    confirmButton = {
                        MoniTextButton(
                            onClick = {
                                confirmDelete = false
                                viewModel.delete()
                                onBack()
                            },
                            contentColor = DebitRed
                        ) { Text("Delete") }
                    },
                    dismissButton = {
                        MoniTextButton(
                            onClick = { confirmDelete = false },
                            contentColor = MutedStone
                        ) { Text("Cancel") }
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
