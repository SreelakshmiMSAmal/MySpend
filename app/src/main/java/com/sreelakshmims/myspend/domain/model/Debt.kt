package com.sreelakshmims.myspend.domain.model

data class Debt(
    val id: Long = 0,
    val personName: String,
    val type: DebtType,
    val amountPaise: Long,
    val date: Long,
    val note: String? = null,
    val status: DebtStatus = DebtStatus.ACTIVE,
    val repayments: List<DebtRepayment> = emptyList()
) {
    val totalRepaidPaise: Long
        get() = repayments.sumOf { it.amountPaise }

    val remainingAmountPaise: Long
        get() = when (status) {
            DebtStatus.SETTLED, DebtStatus.FORGIVEN, DebtStatus.IGNORED -> 0L
            else -> (amountPaise - totalRepaidPaise).coerceAtLeast(0L)
        }

    val unadjustedRemainingAmountPaise: Long
        get() = (amountPaise - totalRepaidPaise).coerceAtLeast(0L)
}
