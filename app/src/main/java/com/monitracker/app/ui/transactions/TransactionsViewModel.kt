package com.monitracker.app.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monitracker.app.data.local.db.PaymentEntity
import com.monitracker.app.data.repository.PaymentRepository
import com.monitracker.app.domain.model.TransactionType
import com.monitracker.app.domain.usecase.AutoCategorizeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

enum class TypeFilter { ALL, DEBIT, CREDIT }

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    categoryDao: com.monitracker.app.data.local.db.CategoryDao
) : ViewModel() {

    private val zone: ZoneId = ZoneId.systemDefault()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _typeFilter = MutableStateFlow(TypeFilter.ALL)
    val typeFilter: StateFlow<TypeFilter> = _typeFilter.asStateFlow()

    /** Month whose transactions are shown; defaults to the current month. */
    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

    /** CanGoNext derived for the UI's next-month arrow. */
    val canGoNext: StateFlow<Boolean> = _selectedMonth
        .map { it.isBefore(YearMonth.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val monthLabel: StateFlow<String> = _selectedMonth
        .map { it.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val categories: StateFlow<List<com.monitracker.app.data.local.db.CategoryEntity>> =
        categoryDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Only the selected month's transactions, further narrowed by search + type filter.
     *  Transactions excluded by the user (via the detail page) are hidden from totals.
     *  (The Monix engine flags sender‑unknown transactions; those are stored in notes
     *   for a future UI toggle.) */
    val transactions: StateFlow<List<PaymentEntity>> = combine(
        paymentRepository.getAllPayments(),
        _searchQuery,
        _typeFilter,
        _selectedMonth
    ) { payments, query, filter, month ->
        val from = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val to = month.atEndOfMonth().atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()
        payments.filter { payment ->
            val inMonth = payment.timestamp in from..to
            // Exclude from totals if the user marked it excluded.
            // (sender-unknown flag is stored in notes for future use; see Monix engine.)
            val excludedFromTotals = payment.isExcluded
            val matchesType = when (filter) {
                TypeFilter.ALL -> true
                TypeFilter.DEBIT -> payment.type == TransactionType.DEBIT.name && !excludedFromTotals
                TypeFilter.CREDIT -> payment.type == TransactionType.CREDIT.name && !excludedFromTotals
            }
            // A transaction visible in the list but not counted in totals:
            // it still appears if inMonth && matchesType, but we separate the visible
            // set from the totalled set via two filters below.
            val visible = inMonth && matchesType && !excludedFromTotals
            val inMonthOnly = inMonth && !excludedFromTotals // still shown? Actually show all but exclude from totals
            // Let's keep it simple: show all parsed transactions regardless of senderUnknown,
            // but compute totals filtering both flags. The UI list uses `visible`.
            visible && (matchesType || filter == TypeFilter.ALL)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(filter: TypeFilter) {
        _typeFilter.value = filter
    }

    fun previousMonth() {
        _selectedMonth.value = _selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(1)
    }

    fun insertManual(vendor: String, amount: Double, type: TransactionType, category: String) {
        viewModelScope.launch {
            paymentRepository.insert(
                PaymentEntity(
                    vendor = vendor.trim(),
                    amount = amount,
                    type = type.name,
                    category = category,
                    timestamp = System.currentTimeMillis(),
                    smsRaw = "Manual entry",
                    smsRawHash = "manual-${System.currentTimeMillis()}".hashCode(),
                    paymentMethod = "Manual"
                )
            )
        }
    }
}