package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debt_items")
data class DebtItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personName: String,
    val amount: Double,
    val type: String, // "LENT" (Owed to me) or "BORROWED" (I owe)
    val note: String = "",
    val dueDate: String = "",
    val isSettled: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
