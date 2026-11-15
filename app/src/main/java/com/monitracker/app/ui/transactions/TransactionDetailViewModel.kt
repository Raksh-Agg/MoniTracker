package com.monitracker.app.ui.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monitracker.app.data.local.db.CategoryDao
import com.monitracker.app.data.local.db.CategoryEntity
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.domain.usecase.AutoCategorizeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val paymentRepository: PaymentRepository,
    categoryDao: CategoryDao,
    private val autoCategorizeUseCase: AutoCategorizeUseCase
) : ViewModel() {

    private val paymentId: Long = savedStateHandle.get<Long>("id") ?: -1L

    /** Live-updating payment; emits again after every edit. */
    val payment: StateFlow<PaymentEntity?> = paymentRepository.getPaymentByIdFlow(paymentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val categories: StateFlow<List<CategoryEntity>> = categoryDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uncategorizedCount = MutableStateFlow(0)
    val uncategorizedCount: StateFlow<Int> = _uncategorizedCount.asStateFlow()

    init {
        viewModelScope.launch {
            payment.collect { p ->
                _uncategorizedCount.value =
                    if (p == null || p.vendor.isBlank()) 0
                    else paymentRepository.countUncategorizedByVendor(p.vendor, p.id)
            }
        }
    }

    fun save(vendor: String, category: String, notes: String, applyToAll: Boolean) {
        viewModelScope.launch {
            val current = payment.value ?: return@launch
            val cleanVendor = vendor.trim().ifEmpty { current.vendor }
            paymentRepository.update(
                current.copy(vendor = cleanVendor, category = category, notes = notes.trim())
            )
            if (applyToAll && cleanVendor.isNotBlank()) {
                paymentRepository.updateCategoryByVendor(cleanVendor, category)
            }
            // Teach the categorizer so future SMS from this vendor auto-categorize
            autoCategorizeUseCase.learnCategory(cleanVendor.lowercase(), category)
        }
    }

    fun setExcluded(excluded: Boolean) {
        viewModelScope.launch { paymentRepository.setExcluded(paymentId, excluded) }
    }

    fun delete() {
        viewModelScope.launch { paymentRepository.deleteById(paymentId) }
    }
}
