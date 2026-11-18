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
    categoryDao: com.monitracker.app.data.local.db.CategoryDao,
    appPreferences: com.monitracker.app.data.AppPreferences
) : ViewModel() {

    private val zone: ZoneId = ZoneId.systemDefault()

    /** "Review highlights" feature flag (live from Settings). */
    val highlightEnabled: StateFlow<Boolean> = appPreferences.highlightEnabled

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
     *  Excluded and unknown-sender transactions STILL APPEAR here (rendered faded)
     *  — they are only dropped from totals, which the DAO queries handle. */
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
            val matchesType = when (filter) {
                TypeFilter.ALL -> true
                TypeFilter.DEBIT -> payment.type == TransactionType.DEBIT.name
                TypeFilter.CREDIT -> payment.type == TransactionType.CREDIT.name
            }
            val matchesQuery = query.isBlank() ||
                payment.vendor.contains(query, ignoreCase = true) ||
                payment.notes.contains(query, ignoreCase = true)
            inMonth && matchesType && matchesQuery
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

    /** Long-press "Highlight / Remove highlight" action on a row. */
    fun toggleHighlight(id: Long) {
        viewModelScope.launch { paymentRepository.toggleHighlight(id) }
    }
}