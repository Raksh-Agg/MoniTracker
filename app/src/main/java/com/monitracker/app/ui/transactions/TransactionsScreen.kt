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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monitracker.app.domain.model.TransactionType
import com.monitracker.app.ui.components.MoniFab
import com.monitracker.app.ui.components.MoniTextButton
import com.monitracker.app.ui.components.TransactionRow
import com.monitracker.app.ui.components.emojiFor
import com.monitracker.app.ui.components.formatAmount
import com.monitracker.app.ui.components.groupedTransactionItems
import com.monitracker.app.ui.theme.BronzeOutline
import com.monitracker.app.ui.theme.Champagne
import com.monitracker.app.ui.theme.CreditGreen
import com.monitracker.app.ui.theme.DebitRed
import com.monitracker.app.ui.theme.DimGrey
import com.monitracker.app.ui.theme.MutedStone
import com.monitracker.app.ui.theme.PaleChampagne

@OptIn(ExperimentalMaterial3Api::class)@Composable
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
                    Icon(
                        Icons.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = PaleChampagne
                    )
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
                        tint = if (canGoNext) PaleChampagne else DimGrey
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
                    label = { Text("All") },
                    border = BorderStroke(
                        1.dp,
                        if (typeFilter == TypeFilter.ALL) {
                            Champagne.copy(alpha = 0.65f)
                        } else {
                            BronzeOutline
                        }
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = MutedStone,
                        selectedContainerColor = Champagne.copy(alpha = 0.16f),
                        selectedLabelColor = PaleChampagne
                    )
                )
                // Red outline for debits, green for credits
                FilterChip(
                    selected = typeFilter == TypeFilter.DEBIT,
                    onClick = { viewModel.setTypeFilter(TypeFilter.DEBIT) },
                    label = { Text("Debits") },
                    border = BorderStroke(1.dp, DebitRed.copy(alpha = 0.8f)),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = DebitRed,
                        selectedContainerColor = DebitRed.copy(alpha = 0.18f),
                        selectedLabelColor = DebitRed
                    )
                )
                FilterChip(
                    selected = typeFilter == TypeFilter.CREDIT,
                    onClick = { viewModel.setTypeFilter(TypeFilter.CREDIT) },
                    label = { Text("Credits") },
                    border = BorderStroke(1.dp, CreditGreen.copy(alpha = 0.8f)),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = CreditGreen,
                        selectedContainerColor = CreditGreen.copy(alpha = 0.18f),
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
                    groupedTransactionItems(
                        transactions = transactions,
                        highlightEnabled = highlightEnabled,
                        onToggleHighlight = viewModel::toggleHighlight,
                        onSelect = onOpenTransaction
                    )
                }
            }
        }

        MoniFab(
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
                        label = { Text("Debit") },
                        border = BorderStroke(1.dp, DebitRed.copy(alpha = 0.8f)),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            labelColor = DebitRed,
                            selectedContainerColor = DebitRed.copy(alpha = 0.18f),
                            selectedLabelColor = DebitRed
                        )
                    )
                    FilterChip(
                        selected = type == TransactionType.CREDIT.name,
                        onClick = { type = TransactionType.CREDIT.name },
                        label = { Text("Credit") },
                        border = BorderStroke(1.dp, CreditGreen.copy(alpha = 0.8f)),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            labelColor = CreditGreen,
                            selectedContainerColor = CreditGreen.copy(alpha = 0.18f),
                            selectedLabelColor = CreditGreen
                        )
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
            MoniTextButton(enabled = valid, onClick = {
                onConfirm(vendor, amount!!, TransactionType.valueOf(type), category)
            }) { Text("Add") }
        },
        dismissButton = {
            MoniTextButton(
                onClick = onDismiss,
                contentColor = MutedStone
            ) { Text("Cancel") }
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
