package com.monitracker.app.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.SmsFailed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monitracker.app.ui.components.CategoryBreakdownBar
import com.monitracker.app.ui.components.MoniTextButton
import com.monitracker.app.ui.components.TransactionRow
import com.monitracker.app.ui.components.formatAmount
import com.monitracker.app.ui.theme.Champagne
import com.monitracker.app.ui.theme.ChampagneSurface
import com.monitracker.app.ui.theme.CreditGreen
import com.monitracker.app.ui.theme.DebitRed
import com.monitracker.app.ui.theme.DimGrey
import com.monitracker.app.ui.theme.PaleChampagne
import java.time.YearMonth

@Composable
fun DashboardScreen(
    onNavigateToTransactions: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onOpenCategory: (category: String, month: YearMonth) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val highlightEnabled by viewModel.highlightEnabled.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        // Title
        Text(
            text = "MoniTracker",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
        )

        // Month selector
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
                text = state.monthLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = viewModel::nextMonth, enabled = state.canGoNext) {
                Icon(
                    Icons.Filled.KeyboardArrowRight,
                    contentDescription = "Next month",
                    tint = if (state.canGoNext) PaleChampagne else DimGrey
                )
            }
        }

        if (state.isEmpty) {
            EmptyStateCard(modifier = Modifier.padding(16.dp))
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            // Summary card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ChampagneSurface
                ),
                border = BorderStroke(1.dp, Champagne.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Net this month",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val net = state.totalCredit - state.totalDebit
                    Text(
                        text = formatAmount(net),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (net >= 0) CreditGreen else DebitRed
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Spent",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatAmount(state.totalDebit),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DebitRed
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Received",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatAmount(state.totalCredit),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = CreditGreen
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Transactions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                state.transactionCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Spending breakdown
            Text(
                text = "Spending Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            if (state.breakdown.isEmpty()) {
                Text(
                    text = "No spending recorded this month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    state.breakdown.forEach { item ->
                        CategoryBreakdownBar(
                            category = item.category,
                            total = item.total,
                            percentage = item.percentage,
                            onClick = { onOpenCategory(item.category, selectedMonth) }
                        )
                    }
                }
            }

            // Recent transactions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                MoniTextButton(onClick = onNavigateToTransactions) {
                    Text("View all")
                }
            }
            if (state.recent.isEmpty()) {
                Text(
                    text = "No transactions this month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                state.recent.forEach { payment ->
                    TransactionRow(
                        payment = payment,
                        highlightEnabled = highlightEnabled,
                        onToggleHighlight = { viewModel.toggleHighlight(payment.id) },
                        onClick = { onOpenTransaction(payment.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.SmsFailed,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No transactions yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Bank and UPI payment SMS will appear here automatically. " +
                    "Grant SMS permission and rescan from Settings if nothing shows up.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
