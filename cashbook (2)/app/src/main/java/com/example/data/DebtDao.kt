package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Query("SELECT * FROM debt_items ORDER BY isSettled ASC, timestamp DESC")
    fun getAllDebts(): Flow<List<DebtItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtItem)

    @Update
    suspend fun updateDebt(debt: DebtItem)

    @Delete
    suspend fun deleteDebt(debt: DebtItem)

    @Query("DELETE FROM debt_items WHERE id = :id")
    suspend fun deleteDebtById(id: Int)

    @Query("DELETE FROM debt_items")
    suspend fun clearAllDebts()
}
