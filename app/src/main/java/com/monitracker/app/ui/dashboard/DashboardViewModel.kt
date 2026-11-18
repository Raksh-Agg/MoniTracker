package com.monitracker.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.domain.model.CategorySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class DashboardUiState(
    val monthLabel: String = "",
    val canGoNext: Boolean = false,
    val totalDebit: Double = 0.0,
    val totalCredit: Double = 0.0,
    val transactionCount: Int = 0,
    val breakdown: List<CategorySummary> = emptyList(),
    val recent: List<PaymentEntity> = emptyList(),
    val isEmpty: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    appPreferences: com.monitracker.app.data.AppPreferences
) : ViewModel() {

    /** "Review highlights" feature flag (live from Settings). */
    val highlightEnabled: StateFlow<Boolean> = appPreferences.highlightEnabled

    /** Long-press "Highlight / Remove highlight" action on a row. */
    fun toggleHighlight(id: Long) {
        viewModelScope.launch { paymentRepository.toggleHighlight(id) }
    }

    private val zone: ZoneId = ZoneId.systemDefault()

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth = _selectedMonth.asStateFlow()

    val uiState: StateFlow<DashboardUiState> = combine(
        paymentRepository.getAllPayments(),
        _selectedMonth
    ) { payments, month ->
        val from = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val to = month.atEndOfMonth().atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()

        val inMonth = payments.filter { it.timestamp in from..to && !it.isExcluded }
        val debits = inMonth.filter { it.type == "DEBIT" }
        val totalDebit = debits.sumOf { it.amount }
        val totalCredit = inMonth.filter { it.type == "CREDIT" }.sumOf { it.amount }

        val breakdown = debits
            .groupBy { it.category }
            .map { (category, list) ->
                val total = list.sumOf { it.amount }
                CategorySummary(
                    category = category,
                    total = total,
                    percentage = if (totalDebit > 0) (total / totalDebit * 100).toFloat() else 0f
                )
            }
            .sortedByDescending { it.total }

        DashboardUiState(
            monthLabel = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)),
            canGoNext = month.isBefore(YearMonth.now()),
            totalDebit = totalDebit,
            totalCredit = totalCredit,
            transactionCount = inMonth.size,
            breakdown = breakdown,
            recent = inMonth.sortedByDescending { it.timestamp }.take(5),
            isEmpty = payments.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            monthLabel = YearMonth.now().format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)),
            canGoNext = false
        )
    )

    fun previousMonth() {
        _selectedMonth.value = _selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(1)
    }
}
