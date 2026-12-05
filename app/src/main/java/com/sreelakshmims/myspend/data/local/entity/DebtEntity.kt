package com.sreelakshmims.myspend.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.model.DebtType

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val personName: String,
    val type: DebtType,
    val amountPaise: Long,
    val date: Long,
    val note: String? = null,
    val status: DebtStatus = DebtStatus.ACTIVE
)
