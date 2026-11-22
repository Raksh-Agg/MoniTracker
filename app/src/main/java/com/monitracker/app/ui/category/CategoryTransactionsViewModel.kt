package com.monitracker.app.ui.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monitracker.app.data.AppPreferences
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.domain.model.monthLabel
import com.monitracker.app.domain.model.monthRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

data class CategoryTransactionsUiState(
    val category: String = "",
    val monthLabel: String = "",
    val transactions: List<PaymentEntity> = emptyList(),
    val total: Double = 0.0
)

/**
 * Backs the "spending breakdown" category detail: every spending transaction
 * in one category for one month. Filters mirror the dashboard breakdown
 * (non-excluded debits only), so the total here matches the tapped bar.
 */
@HiltViewModel
class CategoryTransactionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val paymentRepository: PaymentRepository,
    appPreferences: AppPreferences
) : ViewModel() {

    private val zone: ZoneId = ZoneId.systemDefault()

    val category: String = savedStateHandle.get<String>("category").orEmpty()

    private val month: YearMonth = savedStateHandle.get<String>("month")
        ?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
        ?: YearMonth.now()

    /** "Review highlights" feature flag (live from Settings). */
    val highlightEnabled: StateFlow<Boolean> = appPreferences.highlightEnabled

    private val range = monthRange(month, zone)

    private val monthLabel = monthLabel(month)

    val uiState: StateFlow<CategoryTransactionsUiState> =
        paymentRepository.getPaymentsByCategory(category, range.first, range.last)
            .map { payments ->
                val spending = payments.filter { it.type == "DEBIT" && !it.isExcluded }
                CategoryTransactionsUiState(
                    category = category,
                    monthLabel = monthLabel,
                    transactions = spending,
                    total = spending.sumOf { it.amount }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CategoryTransactionsUiState(
                    category = category,
                    monthLabel = monthLabel
                )
            )

    /** Long-press "Highlight / Remove highlight" action on a row. */
    fun toggleHighlight(id: Long) {
        viewModelScope.launch { paymentRepository.toggleHighlight(id) }
    }
}
