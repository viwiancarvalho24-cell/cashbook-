package com.example.data

import kotlinx.coroutines.flow.Flow

class CashRepository(
    private val dao: CashTransactionDao,
    private val debtDao: DebtDao
) {
    val allTransactions: Flow<List<CashTransaction>> = dao.getAllTransactions()
    val allDebts: Flow<List<DebtItem>> = debtDao.getAllDebts()

    suspend fun insert(transaction: CashTransaction) {
        dao.insertTransaction(transaction)
    }

    suspend fun delete(transaction: CashTransaction) {
        dao.deleteTransaction(transaction)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteTransactionById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
        debtDao.clearAllDebts()
    }

    // Debt Operations
    suspend fun insertDebt(debt: DebtItem) {
        debtDao.insertDebt(debt)
    }

    suspend fun updateDebt(debt: DebtItem) {
        debtDao.updateDebt(debt)
    }

    suspend fun deleteDebt(debt: DebtItem) {
        debtDao.deleteDebt(debt)
    }

    suspend fun deleteDebtById(id: Int) {
        debtDao.deleteDebtById(id)
    }
}
