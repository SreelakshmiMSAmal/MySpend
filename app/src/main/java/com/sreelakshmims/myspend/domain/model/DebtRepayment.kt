package com.sreelakshmims.myspend.domain.model

data class DebtRepayment(
    val id: Long = 0,
    val debtId: Long,
    val amountPaise: Long,
    val repaymentDate: Long,
    val note: String? = null
)
