package com.sreelakshmims.myspend

import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtRepayment
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.model.DebtType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtUnitTest {

    @Test
    fun activeDebt_calculatesRemainingAmountCorrectly() {
        val debt = Debt(
            id = 1,
            personName = "Rahul",
            type = DebtType.LENT,
            amountPaise = 500000, // ₹5,000
            date = System.currentTimeMillis(),
            status = DebtStatus.ACTIVE,
            repayments = emptyList()
        )

        assertEquals(0L, debt.totalRepaidPaise)
        assertEquals(500000L, debt.remainingAmountPaise)
    }

    @Test
    fun debtWithRepayments_calculatesPartialRepaymentsCorrectly() {
        val repayments = listOf(
            DebtRepayment(id = 1, debtId = 1, amountPaise = 200000, repaymentDate = System.currentTimeMillis()), // ₹2,000
            DebtRepayment(id = 2, debtId = 1, amountPaise = 100000, repaymentDate = System.currentTimeMillis())  // ₹1,000
        )
        val debt = Debt(
            id = 1,
            personName = "Rahul",
            type = DebtType.LENT,
            amountPaise = 500000, // ₹5,000
            date = System.currentTimeMillis(),
            status = DebtStatus.PARTIALLY_PAID,
            repayments = repayments
        )

        assertEquals(300000L, debt.totalRepaidPaise)
        assertEquals(200000L, debt.remainingAmountPaise)
    }

    @Test
    fun forgivenDebt_preservesOriginalAmountAndRepaymentsButSetsRemainingToZero() {
        val repayments = listOf(
            DebtRepayment(id = 1, debtId = 1, amountPaise = 200000, repaymentDate = System.currentTimeMillis()) // ₹2,000
        )
        val debt = Debt(
            id = 1,
            personName = "Brother",
            type = DebtType.LENT,
            amountPaise = 500000, // ₹5,000
            date = System.currentTimeMillis(),
            status = DebtStatus.FORGIVEN,
            repayments = repayments
        )

        assertEquals(500000L, debt.amountPaise)
        assertEquals(200000L, debt.totalRepaidPaise)
        assertEquals(0L, debt.remainingAmountPaise)
        assertEquals(300000L, debt.unadjustedRemainingAmountPaise)
    }

    @Test
    fun ignoredDebt_preservesOriginalAmountAndSetsRemainingToZero() {
        val debt = Debt(
            id = 1,
            personName = "Friend",
            type = DebtType.BORROWED,
            amountPaise = 300000, // ₹3,000
            date = System.currentTimeMillis(),
            status = DebtStatus.IGNORED,
            repayments = emptyList()
        )

        assertEquals(300000L, debt.amountPaise)
        assertEquals(0L, debt.totalRepaidPaise)
        assertEquals(0L, debt.remainingAmountPaise)
    }
}
