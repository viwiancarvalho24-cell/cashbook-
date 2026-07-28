package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CashRepository
import com.example.data.CashTransaction
import com.example.data.DebtItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class CashViewModel(private val repository: CashRepository) : ViewModel() {

    val transactions: StateFlow<List<CashTransaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalBalance: StateFlow<Double> = transactions.map { list ->
        list.fold(0.0) { acc, transaction ->
            when (transaction.type) {
                "IN" -> acc + transaction.amount
                "OUT" -> acc - transaction.amount
                else -> acc
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val cashInThisMonth: StateFlow<Double> = transactions.map { list ->
        val startOfMonth = getStartOfMonthTimestamp()
        list.filter { it.type == "IN" && it.timestamp >= startOfMonth }
            .sumOf { it.amount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val cashOutThisMonth: StateFlow<Double> = transactions.map { list ->
        val startOfMonth = getStartOfMonthTimestamp()
        list.filter { it.type == "OUT" && it.timestamp >= startOfMonth }
            .sumOf { it.amount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val categoryBreakdown: StateFlow<Map<String, Double>> = transactions.map { list ->
        list.filter { it.type == "OUT" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    // Historical daily balances for the last 7 days (including today)
    val dailyBalances: StateFlow<List<DailyBalancePoint>> = transactions.map { list ->
        val calendar = Calendar.getInstance()
        // Reset calendar to end of today (23:59:59)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)

        val daysList = List(7) { index ->
            val cal = calendar.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, -index)
            cal.timeInMillis
        }.reversed()

        daysList.map { dayEndTime ->
            val balanceAtDayEnd = list.filter { it.timestamp <= dayEndTime }
                .fold(0.0) { acc, transaction ->
                    when (transaction.type) {
                        "IN" -> acc + transaction.amount
                        "OUT" -> acc - transaction.amount
                        else -> acc
                    }
                }
            val cal = Calendar.getInstance()
            cal.timeInMillis = dayEndTime
            val label = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "Sun"
                Calendar.MONDAY -> "Mon"
                Calendar.TUESDAY -> "Tue"
                Calendar.WEDNESDAY -> "Wed"
                Calendar.THURSDAY -> "Thu"
                Calendar.FRIDAY -> "Fri"
                Calendar.SATURDAY -> "Sat"
                else -> ""
            }
            DailyBalancePoint(label = label, balance = balanceAtDayEnd)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val debts: StateFlow<List<DebtItem>> = repository.allDebts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalOwedToMe: StateFlow<Double> = debts.map { list ->
        list.filter { !it.isSettled && it.type == "LENT" }.sumOf { it.amount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val totalIOwe: StateFlow<Double> = debts.map { list ->
        list.filter { !it.isSettled && it.type == "BORROWED" }.sumOf { it.amount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    fun addTransaction(amount: Double, type: String, category: String, note: String, timestamp: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.insert(
                CashTransaction(
                    amount = amount,
                    type = type,
                    category = category,
                    note = note,
                    timestamp = timestamp
                )
            )
        }
    }

    fun deleteTransaction(transaction: CashTransaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    fun deleteTransactionById(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun reconcileBalance(actualCashCounted: Double, note: String = "Physical Cash Reconciliation") {
        viewModelScope.launch {
            val current = totalBalance.value
            val diff = actualCashCounted - current
            if (diff != 0.0) {
                val type = if (diff > 0) "IN" else "OUT"
                val amount = kotlin.math.abs(diff)
                repository.insert(
                    CashTransaction(
                        amount = amount,
                        type = type,
                        category = "Reconciliation",
                        note = if (note.isBlank()) "Physical Cash Adjustment" else note,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // Debt Operations
    fun addDebt(personName: String, amount: Double, type: String, note: String = "", dueDate: String = "") {
        viewModelScope.launch {
            repository.insertDebt(
                DebtItem(
                    personName = personName,
                    amount = amount,
                    type = type,
                    note = note,
                    dueDate = dueDate,
                    isSettled = false,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleDebtSettled(debt: DebtItem, recordAsCashTransaction: Boolean = false) {
        viewModelScope.launch {
            val updated = debt.copy(isSettled = !debt.isSettled)
            repository.updateDebt(updated)

            // Optionally record in Cash Wallet when settling
            if (updated.isSettled && recordAsCashTransaction) {
                if (debt.type == "LENT") {
                    // Money returned to you = CASH IN
                    addTransaction(
                        amount = debt.amount,
                        type = "IN",
                        category = "Debt Settlement",
                        note = "Settled debt from ${debt.personName}"
                    )
                } else {
                    // Paid back borrowed money = CASH OUT
                    addTransaction(
                        amount = debt.amount,
                        type = "OUT",
                        category = "Debt Settlement",
                        note = "Repaid debt to ${debt.personName}"
                    )
                }
            }
        }
    }

    fun deleteDebt(debt: DebtItem) {
        viewModelScope.launch {
            repository.deleteDebt(debt)
        }
    }

    private fun getStartOfMonthTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

data class DailyBalancePoint(
    val label: String,
    val balance: Double
)

class CashViewModelFactory(private val repository: CashRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CashViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CashViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
