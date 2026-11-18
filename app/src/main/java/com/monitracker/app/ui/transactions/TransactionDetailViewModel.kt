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

    /** Past transactions sharing this row's merchant address (merchantKey),
     *  newest first. Shown in the "apply to past transactions?" preview. */
    private val _pastTransactions = MutableStateFlow<List<PaymentEntity>>(emptyList())
    val pastTransactions: StateFlow<List<PaymentEntity>> = _pastTransactions.asStateFlow()

    init {
        viewModelScope.launch {
            payment.collect { p ->
                _pastTransactions.value =
                    if (p == null || p.merchantKey.isBlank()) emptyList()
                    else paymentRepository.getPastByMerchantKey(p.merchantKey, p.id)
            }
        }
    }

    /** Save edits to THIS transaction only. Field-specific so back-to-back
     *  edits never clobber each other via a stale entity copy. */
    fun saveVendor(vendor: String) {
        viewModelScope.launch {
            val current = payment.value ?: return@launch
            val clean = vendor.trim().ifEmpty { current.vendor }
            paymentRepository.updateVendor(current.id, clean)
            autoCategorizeUseCase.learnCategory(clean.lowercase(), current.category)
        }
    }

    fun saveCategory(category: String) {
        viewModelScope.launch {
            val current = payment.value ?: return@launch
            paymentRepository.updateCategoryById(current.id, category)
            autoCategorizeUseCase.learnCategory(current.vendor.lowercase(), category)
        }
    }

    fun saveNotes(notes: String) {
        viewModelScope.launch {
            val current = payment.value ?: return@launch
            paymentRepository.updateNotesById(current.id, notes.trim())
        }
    }

    /** Apply the edited vendor + category to every past transaction of the
     *  same merchant address (the preview dialog's "Update all" action). */
    fun applyToAllPast(vendor: String, category: String) {
        viewModelScope.launch {
            val current = payment.value ?: return@launch
            if (current.merchantKey.isBlank()) return@launch
            paymentRepository.applyVendorCategoryToMerchantKey(
                current.merchantKey, vendor.trim(), category, current.id
            )
        }
    }

    fun setExcluded(excluded: Boolean) {
        viewModelScope.launch { paymentRepository.setExcluded(paymentId, excluded) }
    }

    fun delete() {
        viewModelScope.launch { paymentRepository.deleteById(paymentId) }
    }
}
