package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_transactions")
data class CashTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val type: String, // "IN", "OUT", "RECONCILE"
    val category: String, // e.g., "Food", "Salary", "Fuel", "Shopping", "Reconciliation", "Other"
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
