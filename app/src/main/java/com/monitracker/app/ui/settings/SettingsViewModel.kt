package com.monitracker.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monitracker.app.data.backup.BackupManager
import com.monitracker.app.data.local.db.CategoryDao
import com.monitracker.app.data.local.db.CategoryEntity
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.data.sms.SmsInboxScanner
import com.monitracker.app.data.sms.SmsProcessor
import com.monitracker.app.data.sms.samplePaymentSms
import com.monitracker.app.notifications.SpendReports
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val categoryDao: CategoryDao,
    private val appPreferences: com.monitracker.app.data.AppPreferences,
    private val backupManager: BackupManager,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    val highlightEnabled: StateFlow<Boolean> = appPreferences.highlightEnabled

    fun setHighlightEnabled(enabled: Boolean) = appPreferences.setHighlightEnabled(enabled)

    val transactionCount: StateFlow<Int> = paymentRepository.getAllPayments()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val categories: StateFlow<List<CategoryEntity>> = categoryDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    /** Which scan op is running ("resync" / "rescan") while [scanning] is true. */
    private val _scanningOp = MutableStateFlow<String?>(null)
    val scanningOp: StateFlow<String?> = _scanningOp.asStateFlow()

    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult: StateFlow<String?> = _scanResult.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /** Resync: cheap pass over the inbox — inserts only NEW messages,
     *  existing rows are deduped, never re-parsed. */
    fun resyncInbox() {
        if (_scanning.value) return
        viewModelScope.launch {
            _scanning.value = true
            _scanningOp.value = "resync"
            _scanResult.value = null
            try {
                val stats = SmsInboxScanner(appContext).scanAll(reevaluate = false)
                _scanResult.value = stats.toString()
            } catch (e: Exception) {
                _scanResult.value = "Sync failed: ${e.message}"
            } finally {
                _scanning.value = false
                _scanningOp.value = null
            }
        }
    }

    /** Rescan: full re-filter — every inbox message is re-parsed with the
     *  current Monix engine and legacy rows are replaced or removed. */
    fun rescanInbox() {
        if (_scanning.value) return
        viewModelScope.launch {
            _scanning.value = true
            _scanningOp.value = "rescan"
            _scanResult.value = null
            try {
                // Manual rescan: full re-filter — every inbox message is
                // re-parsed with the current Monix engine and existing
                // legacy rows are replaced or removed (not just deduped).
                val stats = SmsInboxScanner(appContext).scanAll(reevaluate = true)
                _scanResult.value = stats.toString()
            } catch (e: Exception) {
                _scanResult.value = "Scan failed: ${e.message}"
            } finally {
                _scanning.value = false
                _scanningOp.value = null
            }
        }
    }

    /**
     * Debugging aid: runs realistic Indian bank/UPI SMS samples through the
     * real pipeline (parser -> categorizer -> DB) so the UI can be verified
     * on a device or emulator without waiting for real bank SMS.
     */
    fun loadSampleData() {
        if (_scanning.value) return
        viewModelScope.launch {
            _scanning.value = true
            _scanResult.value = null
            try {
                val processor = SmsProcessor(appContext)
                var inserted = 0
                samplePaymentSms.forEach { body ->
                    if (processor.process(body, "DEMO")) inserted++
                }
                _scanResult.value = "Sample data: $inserted of ${samplePaymentSms.size} transactions inserted"
            } catch (e: Exception) {
                _scanResult.value = "Sample load failed: ${e.message}"
            } finally {
                _scanning.value = false
            }
        }
    }

    fun addCategory(name: String, emoji: String) {
        viewModelScope.launch {
            val clean = name.trim()
            if (clean.isEmpty()) {
                _message.value = "Category name cannot be empty"
                return@launch
            }
            if (categoryDao.getByName(clean) != null) {
                _message.value = "Category \"$clean\" already exists"
                return@launch
            }
            categoryDao.insert(
                CategoryEntity(
                    name = clean,
                    emoji = emoji.trim().ifEmpty { "📦" },
                    sortOrder = 999
                )
            )
            _message.value = null
        }
    }

    fun updateCategory(id: Long, name: String, emoji: String) {
        viewModelScope.launch {
            val clean = name.trim()
            if (clean.isEmpty()) {
                _message.value = "Category name cannot be empty"
                return@launch
            }
            categoryDao.update(id, clean, emoji.trim().ifEmpty { "📦" })
            _message.value = null
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (categoryDao.isCategoryInUse(category.name)) {
                _message.value = "\"${category.name}\" is in use and cannot be deleted"
            } else {
                categoryDao.deleteById(category.id)
                _message.value = null
            }
        }
    }

    fun clearAllTransactions() {
        viewModelScope.launch {
            paymentRepository.deleteAllPayments()
            _message.value = "All transactions deleted"
        }
    }

    // --- Backup / restore ------------------------------------------------

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val stats = backupManager.exportTo(uri)
                _message.value =
                    "Backup exported: ${stats.payments} transactions, ${stats.categories} categories"
            } catch (e: Exception) {
                _message.value = "Export failed: ${e.message}"
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val stats = backupManager.importFrom(uri)
                _message.value = "Backup restored: ${stats.payments} transactions"
            } catch (e: Exception) {
                _message.value = "Import failed: ${e.message}"
            }
        }
    }

    /** Post the daily report immediately so the content can be checked. */
    fun sendTestReport() {
        viewModelScope.launch {
            try {
                val posted = SpendReports.sendDailyNow(appContext)
                _message.value = if (posted) {
                    "Test notification sent"
                } else {
                    "Notifications are blocked — allow them in system settings"
                }
            } catch (e: Exception) {
                _message.value = "Notification failed: ${e.message}"
            }
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
