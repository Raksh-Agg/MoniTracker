package com.monitracker.app.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monitracker.app.data.local.db.CategoryEntity
import com.monitracker.app.notifications.SpendReports
import com.monitracker.app.ui.components.MoniPrimaryButton
import com.monitracker.app.ui.components.MoniSecondaryButton
import com.monitracker.app.ui.components.MoniTextButton
import com.monitracker.app.ui.components.formatAmount
import com.monitracker.app.ui.theme.DebitRed
import com.monitracker.app.ui.theme.MutedStone
import com.monitracker.app.ui.theme.PaleChampagne
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val transactionCount by viewModel.transactionCount.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val scanning by viewModel.scanning.collectAsStateWithLifecycle()
    val scanningOp by viewModel.scanningOp.collectAsStateWithLifecycle()
    val highlightEnabled by viewModel.highlightEnabled.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var showConfirmRescan by rememberSaveable { mutableStateOf(false) }

    // Exact alarms ("Alarms & reminders") may be off on Android 12+; refresh
    // when returning from system settings so the warning disappears.
    val context = LocalContext.current
    var exactAlarms by remember { mutableStateOf(SpendReports.canScheduleExact(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        exactAlarms = SpendReports.canScheduleExact(context)
    }

    var showAddCategory by rememberSaveable { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }
    var showImportConfirm by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(viewModel::exportBackup) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importBackup) }

    // Surface transient messages once
    message?.let { msg ->
        AlertDialog(
            onDismissRequest = viewModel::consumeMessage,
            title = { Text("Notice") },
            text = { Text(msg) },
            confirmButton = {
                MoniTextButton(onClick = viewModel::consumeMessage) { Text("OK") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }

        // --- SMS scanning -------------------------------------------------
        item {
            SectionCard(title = "SMS Scanner") {
                Text(
                    text = "Transactions stored: $transactionCount",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Resync: dedup-only pass (adds new messages, never re-parses).
                    MoniSecondaryButton(
                        onClick = viewModel::resyncInbox,
                        enabled = !scanning,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (scanningOp == "resync") {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                        }
                        Text("Resync")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    // Rescan: full re-filter through Monix (replaces/removes
                    // legacy rows) — requires confirmation.
                    MoniPrimaryButton(
                        onClick = { showConfirmRescan = true },
                        enabled = !scanning,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (scanningOp == "rescan") {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Scanning…")
                        } else {
                            Text("Rescan")
                        }
                    }
                }
                if (showConfirmRescan) {
                    AlertDialog(
                        onDismissRequest = { showConfirmRescan = false },
                        title = { Text("Rescan inbox?") },
                        text = {
                            Text(
                                "Every SMS will be re-parsed with the current engine. " +
                                    "Old mis-parsed rows are replaced or removed, and " +
                                    "your manual exclusions/notes are kept. Continue?"
                            )
                        },
                        confirmButton = {
                            MoniTextButton(onClick = {
                                showConfirmRescan = false
                                viewModel.rescanInbox()
                            }) { Text("Rescan") }
                        },
                        dismissButton = {
                            MoniTextButton(
                                onClick = { showConfirmRescan = false },
                                contentColor = MutedStone
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }
                scanResult?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                MoniSecondaryButton(
                    onClick = viewModel::loadSampleData,
                    enabled = !scanning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Load sample data (testing)")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "New payment SMS are captured automatically once permission is granted.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- Review highlights ---------------------------------------------
        item {
            SectionCard(title = "Review highlights") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Mark transactions as reviewed",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Long-press a transaction to highlight it — everything " +
                                "since your last highlight is marked as covered. " +
                                "Highlighted rows get a soft amber tint.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = highlightEnabled,
                        onCheckedChange = viewModel::setHighlightEnabled
                    )
                }
            }
        }

        // --- Categories ---------------------------------------------------
        item {
            SectionCard(title = "Categories") {
                categories.forEach { category ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editingCategory = category }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(category.emoji, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { editingCategory = category }) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Edit ${category.name}",
                                tint = PaleChampagne
                            )
                        }
                        IconButton(onClick = { viewModel.deleteCategory(category) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete ${category.name}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Spacer(modifier = Modifier.height(8.dp))
                MoniTextButton(onClick = { showAddCategory = true }) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Add category")
                }
            }
        }

        // --- Spending reports ----------------------------------------------
        item {
            SectionCard(title = "Spending reports") {
                Text(
                    "Daily at 11:00 PM · Weekly on Sunday at 10:00 PM",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!exactAlarms) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Exact alarms are off, so reports can arrive late. " +
                            "Allow \"Alarms & reminders\" for MoniTracker.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MoniSecondaryButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                            .setData(Uri.parse("package:${context.packageName}"))
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Allow exact timing")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                MoniSecondaryButton(
                    onClick = viewModel::sendTestReport,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send test notification")
                }
            }
        }

        // --- Danger zone ---------------------------------------------------
        item {
            SectionCard(title = "Data") {
                MoniSecondaryButton(
                    onClick = { exportLauncher.launch("monitracker-backup.json") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export backup")
                }
                Spacer(modifier = Modifier.height(8.dp))
                MoniSecondaryButton(
                    onClick = { showImportConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Import backup")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "A backup file keeps your transactions, notes, categories and " +
                        "settings safe across an uninstall/reinstall.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                MoniSecondaryButton(
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    contentColor = DebitRed,
                    borderColor = DebitRed.copy(alpha = 0.45f)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Clear all transactions")
                }
            }
        }
    }

    if (showAddCategory) {
        CategoryDialog(
            title = "Add Category",
            initialName = "",
            initialEmoji = "",
            onDismiss = { showAddCategory = false },
            onConfirm = { name, emoji ->
                viewModel.addCategory(name, emoji)
                showAddCategory = false
            }
        )
    }

    editingCategory?.let { category ->
        CategoryDialog(
            title = "Edit Category",
            initialName = category.name,
            initialEmoji = category.emoji,
            onDismiss = { editingCategory = null },
            onConfirm = { name, emoji ->
                viewModel.updateCategory(category.id, name, emoji)
                editingCategory = null
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all transactions?") },
            text = { Text("All stored transactions will be permanently deleted.") },
            confirmButton = {
                MoniTextButton(
                    onClick = {
                        viewModel.clearAllTransactions()
                        showClearConfirm = false
                    },
                    contentColor = DebitRed
                ) { Text("Delete") }
            },
            dismissButton = {
                MoniTextButton(
                    onClick = { showClearConfirm = false },
                    contentColor = MutedStone
                ) { Text("Cancel") }
            }
        )
    }

    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            title = { Text("Import backup?") },
            text = {
                Text(
                    "This replaces all current transactions, notes, categories and " +
                        "settings with the contents of the backup file."
                )
            },
            confirmButton = {
                MoniTextButton(onClick = {
                    showImportConfirm = false
                    importLauncher.launch(arrayOf("*/*"))
                }) { Text("Choose file") }
            },
            dismissButton = {
                MoniTextButton(
                    onClick = { showImportConfirm = false },
                    contentColor = MutedStone
                ) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun CategoryDialog(
    title: String,
    initialName: String,
    initialEmoji: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, emoji: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var emoji by rememberSaveable { mutableStateOf(initialEmoji) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = emoji,
                    onValueChange = { emoji = it.take(2) },
                    label = { Text("Emoji (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            MoniTextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, emoji) }
            ) { Text("Save") }
        },
        dismissButton = {
            MoniTextButton(
                onClick = onDismiss,
                contentColor = MutedStone
            ) { Text("Cancel") }
        }
    )
}
