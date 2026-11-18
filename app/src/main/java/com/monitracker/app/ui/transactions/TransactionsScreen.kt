package com.monitracker.app.ui.transactions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.domain.model.TransactionType
import com.monitracker.app.ui.components.TransactionRow
import com.monitracker.app.ui.components.emojiFor
import com.monitracker.app.ui.components.formatAmount
import com.monitracker.app.ui.theme.CreditGreen
import com.monitracker.app.ui.theme.DebitRed
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateHeaderFormat = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onOpenTransaction: (Long) -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel()
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val typeFilter by viewModel.typeFilter.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val monthLabel by viewModel.monthLabel.collectAsStateWithLifecycle()
    val canGoNext by viewModel.canGoNext.collectAsStateWithLifecycle()
    val highlightEnabled by viewModel.highlightEnabled.collectAsStateWithLifecycle()

    // Jump back to the top whenever the view's filters change - otherwise the
    // list keeps the old scroll offset (e.g. stuck at the last transaction
    // after switching Credits -> All).
    val listState = rememberLazyListState()
    LaunchedEffect(typeFilter, monthLabel, searchQuery) {
        listState.scrollToItem(0)
    }

    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Transactions",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )

            // Month selector — only the selected month's transactions are shown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = viewModel::previousMonth) {
                    Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = viewModel::nextMonth, enabled = canGoNext) {
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = if (canGoNext) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search transactions…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = typeFilter == TypeFilter.ALL,
                    onClick = { viewModel.setTypeFilter(TypeFilter.ALL) },
                    label = { Text("All") }
                )
                // Red outline for debits, green for credits
                FilterChip(
                    selected = typeFilter == TypeFilter.DEBIT,
                    onClick = { viewModel.setTypeFilter(TypeFilter.DEBIT) },
                    label = { Text("Debits") },
                    border = BorderStroke(1.dp, DebitRed),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = DebitRed,
                        selectedContainerColor = DebitRed.copy(alpha = 0.15f),
                        selectedLabelColor = DebitRed
                    )
                )
                FilterChip(
                    selected = typeFilter == TypeFilter.CREDIT,
                    onClick = { viewModel.setTypeFilter(TypeFilter.CREDIT) },
                    label = { Text("Credits") },
                    border = BorderStroke(1.dp, CreditGreen),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = CreditGreen,
                        selectedContainerColor = CreditGreen.copy(alpha = 0.15f),
                        selectedLabelColor = CreditGreen
                    )
                )
            }

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "No results for \"$searchQuery\" in $monthLabel"
                            transactions.isEmpty() && typeFilter == TypeFilter.ALL ->
                                "No transactions in $monthLabel."
                            else -> "No matching transactions in $monthLabel."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    groupedByDate(
                        transactions = transactions,
                        highlightEnabled = highlightEnabled,
                        onToggleHighlight = viewModel::toggleHighlight,
                        onSelect = onOpenTransaction
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add transaction")
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            categories = categories.map { it.name },
            onDismiss = { showAddDialog = false },
            onConfirm = { vendor, amount, type, category ->
                viewModel.insertManual(vendor, amount, type, category)
                showAddDialog = false
            }
        )
    }
}

private fun LazyListScope.groupedByDate(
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
            else -> date.format(dateHeaderFormat)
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

// ---------------------------------------------------------------------------
// Add transaction dialog
// ---------------------------------------------------------------------------

@Composable
private fun AddTransactionDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (vendor: String, amount: Double, type: TransactionType, category: String) -> Unit
) {
    var vendor by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(TransactionType.DEBIT.name) }
    var category by rememberSaveable { mutableStateOf("Other") }
    var expanded by remember { mutableStateOf(false) }

    val amount = amountText.replace(",", "").toDoubleOrNull()
    val valid = vendor.isNotBlank() && amount != null && amount > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Transaction") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = vendor,
                    onValueChange = { vendor = it },
                    label = { Text("Vendor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.DEBIT.name,
                        onClick = { type = TransactionType.DEBIT.name },
                        label = { Text("Debit") }
                    )
                    FilterChip(
                        selected = type == TransactionType.CREDIT.name,
                        onClick = { type = TransactionType.CREDIT.name },
                        label = { Text("Credit") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                CategoryDropdown(
                    categories = categories,
                    selected = category,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    onSelect = { category = it; expanded = false }
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onConfirm(vendor, amount!!, TransactionType.valueOf(type), category)
            }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ---------------------------------------------------------------------------
// Shared category dropdown
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    categories: List<String>,
    selected: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit
) {
    // Make sure the selected value is offered even if the category table
    // was modified after this payment was recorded.
    val options = remember(categories, selected) {
        (listOf(selected) + categories).distinct()
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange
    ) {
        OutlinedTextField(
            value = "${emojiFor(selected)}  $selected",
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${emojiFor(option)}  $option") },
                    onClick = { onSelect(option) }
                )
            }
        }
    }
}
