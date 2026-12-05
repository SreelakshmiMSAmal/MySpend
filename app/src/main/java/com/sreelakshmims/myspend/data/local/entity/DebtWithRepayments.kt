package com.sreelakshmims.myspend.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class DebtWithRepayments(
    @Embedded val debt: DebtEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "debtId"
    )
    val repayments: List<DebtRepaymentEntity>
)
