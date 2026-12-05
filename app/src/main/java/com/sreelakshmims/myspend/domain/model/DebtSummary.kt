package com.sreelakshmims.myspend.domain.model

data class DebtSummary(
    val totalLentPaise: Long = 0L,
    val totalBorrowedPaise: Long = 0L,
    val totalRepaidToMePaise: Long = 0L,
    val totalRepaidToOthersPaise: Long = 0L,
    val currentlyOwedToMePaise: Long = 0L,
    val currentlyOwedToOthersPaise: Long = 0L
)
