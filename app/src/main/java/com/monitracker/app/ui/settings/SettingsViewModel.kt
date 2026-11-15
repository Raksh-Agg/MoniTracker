package com.monitracker.app.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monitracker.app.data.local.db.CategoryDao
import com.monitracker.app.data.local.db.CategoryEntity
import com.monitracker.app.data.repository.CategoryRepository
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.data.sms.SmsInboxScanner
import com.monitracker.app.data.sms.SmsProcessor
import com.monitracker.app.data.sms.samplePaymentSms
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
    merchantCategoryRepository: CategoryRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    val transactionCount: StateFlow<Int> = paymentRepository.getAllPayments()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val categories: StateFlow<List<CategoryEntity>> = categoryDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val learnedVendors = merchantCategoryRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult: StateFlow<String?> = _scanResult.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun rescanInbox() {
        if (_scanning.value) return
        viewModelScope.launch {
            _scanning.value = true
            _scanResult.value = null
            try {
                val stats = SmsInboxScanner(appContext).scanAll()
                _scanResult.value = stats.toString()
            } catch (e: Exception) {
                _scanResult.value = "Scan failed: ${e.message}"
            } finally {
                _scanning.value = false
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

    fun consumeMessage() {
        _message.value = null
    }
}
