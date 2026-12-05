package com.sreelakshmims.myspend.data.local.dao

import androidx.room.*
import com.sreelakshmims.myspend.data.local.entity.DebtEntity
import com.sreelakshmims.myspend.data.local.entity.DebtRepaymentEntity
import com.sreelakshmims.myspend.data.local.entity.DebtWithRepayments
import com.sreelakshmims.myspend.domain.model.DebtStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Delete
    suspend fun deleteDebt(debt: DebtEntity)

    @Transaction
    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getDebtById(id: Long): DebtWithRepayments?

    @Transaction
    @Query("SELECT * FROM debts ORDER BY date DESC")
    fun getAllDebtsWithRepayments(): Flow<List<DebtWithRepayments>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepayment(repayment: DebtRepaymentEntity): Long

    @Delete
    suspend fun deleteRepayment(repayment: DebtRepaymentEntity)

    @Query("UPDATE debts SET status = :status WHERE id = :id")
    suspend fun updateDebtStatus(id: Long, status: DebtStatus)
}
