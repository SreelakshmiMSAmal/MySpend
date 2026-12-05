package com.sreelakshmims.myspend.data.repository

import com.sreelakshmims.myspend.data.local.dao.DebtDao
import com.sreelakshmims.myspend.data.toDebt
import com.sreelakshmims.myspend.data.toEntity
import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtRepayment
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.repository.DebtRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DebtRepositoryImpl @Inject constructor(
    private val debtDao: DebtDao
) : DebtRepository {

    override fun getAllDebts(): Flow<List<Debt>> {
        return debtDao.getAllDebtsWithRepayments().map { list ->
            list.map { it.toDebt() }
        }
    }

    override suspend fun getDebtById(id: Long): Debt? {
        return debtDao.getDebtById(id)?.toDebt()
    }

    override suspend fun insertDebt(debt: Debt): Long {
        return debtDao.insertDebt(debt.toEntity())
    }

    override suspend fun updateDebt(debt: Debt) {
        debtDao.updateDebt(debt.toEntity())
    }

    override suspend fun deleteDebt(debt: Debt) {
        debtDao.deleteDebt(debt.toEntity())
    }

    override suspend fun addRepayment(repayment: DebtRepayment) {
        debtDao.insertRepayment(repayment.toEntity())
        val updatedDebt = debtDao.getDebtById(repayment.debtId)?.toDebt()
        if (updatedDebt != null && updatedDebt.status != DebtStatus.FORGIVEN && updatedDebt.status != DebtStatus.IGNORED) {
            if (updatedDebt.unadjustedRemainingAmountPaise <= 0) {
                debtDao.updateDebtStatus(repayment.debtId, DebtStatus.SETTLED)
            } else if (updatedDebt.repayments.isNotEmpty() && updatedDebt.status == DebtStatus.ACTIVE) {
                debtDao.updateDebtStatus(repayment.debtId, DebtStatus.PARTIALLY_PAID)
            }
        }
    }

    override suspend fun deleteRepayment(repayment: DebtRepayment) {
        debtDao.deleteRepayment(repayment.toEntity())
        val updatedDebt = debtDao.getDebtById(repayment.debtId)?.toDebt()
        if (updatedDebt != null && updatedDebt.status != DebtStatus.FORGIVEN && updatedDebt.status != DebtStatus.IGNORED) {
            if (updatedDebt.unadjustedRemainingAmountPaise <= 0) {
                debtDao.updateDebtStatus(repayment.debtId, DebtStatus.SETTLED)
            } else if (updatedDebt.repayments.isEmpty() && updatedDebt.status == DebtStatus.PARTIALLY_PAID) {
                debtDao.updateDebtStatus(repayment.debtId, DebtStatus.ACTIVE)
            } else if (updatedDebt.unadjustedRemainingAmountPaise > 0 && updatedDebt.status == DebtStatus.SETTLED) {
                val newStatus = if (updatedDebt.repayments.isNotEmpty()) DebtStatus.PARTIALLY_PAID else DebtStatus.ACTIVE
                debtDao.updateDebtStatus(repayment.debtId, newStatus)
            }
        }
    }

    override suspend fun updateDebtStatus(debtId: Long, status: DebtStatus) {
        debtDao.updateDebtStatus(debtId, status)
    }
}
