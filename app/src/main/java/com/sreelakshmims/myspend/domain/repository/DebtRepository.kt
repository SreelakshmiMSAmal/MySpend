package com.sreelakshmims.myspend.domain.repository

import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtRepayment
import com.sreelakshmims.myspend.domain.model.DebtStatus
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    fun getAllDebts(): Flow<List<Debt>>
    suspend fun getDebtById(id: Long): Debt?
    suspend fun insertDebt(debt: Debt): Long
    suspend fun updateDebt(debt: Debt)
    suspend fun deleteDebt(debt: Debt)
    suspend fun addRepayment(repayment: DebtRepayment)
    suspend fun deleteRepayment(repayment: DebtRepayment)
    suspend fun updateDebtStatus(debtId: Long, status: DebtStatus)
}
