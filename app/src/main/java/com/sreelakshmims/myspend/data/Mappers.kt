package com.sreelakshmims.myspend.data

import com.sreelakshmims.myspend.data.local.entity.CategoryEntity
import com.sreelakshmims.myspend.data.local.entity.DebtEntity
import com.sreelakshmims.myspend.data.local.entity.DebtRepaymentEntity
import com.sreelakshmims.myspend.data.local.entity.DebtWithRepayments
import com.sreelakshmims.myspend.data.local.entity.ExpenseEntity
import com.sreelakshmims.myspend.data.local.entity.PaymentMethodEntity
import com.sreelakshmims.myspend.domain.model.Category
import com.sreelakshmims.myspend.domain.model.Debt
import com.sreelakshmims.myspend.domain.model.DebtRepayment
import com.sreelakshmims.myspend.domain.model.Expense
import com.sreelakshmims.myspend.domain.model.PaymentMethod

fun CategoryEntity.toCategory(): Category {
    return Category(id, name, icon, color, isDefault, necessity)
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(id, name, icon, color, isDefault, necessity)
}

fun PaymentMethodEntity.toPaymentMethod(): PaymentMethod {
    return PaymentMethod(id, name, isDefault)
}

fun PaymentMethod.toEntity(): PaymentMethodEntity {
    return PaymentMethodEntity(id, name, isDefault)
}

fun ExpenseEntity.toExpense(category: Category, paymentMethod: PaymentMethod): Expense {
    return Expense(
        id = id,
        amountPaise = amountPaise,
        category = category,
        paymentMethod = paymentMethod,
        expenseDate = expenseDate,
        merchant = merchant,
        note = note,
        createdAt = createdAt
    )
}

fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        amountPaise = amountPaise,
        categoryId = category.id,
        paymentMethodId = paymentMethod.id,
        expenseDate = expenseDate,
        merchant = merchant,
        note = note,
        createdAt = createdAt
    )
}

fun DebtRepaymentEntity.toDebtRepayment(): DebtRepayment {
    return DebtRepayment(
        id = id,
        debtId = debtId,
        amountPaise = amountPaise,
        repaymentDate = repaymentDate,
        note = note
    )
}

fun DebtRepayment.toEntity(): DebtRepaymentEntity {
    return DebtRepaymentEntity(
        id = id,
        debtId = debtId,
        amountPaise = amountPaise,
        repaymentDate = repaymentDate,
        note = note
    )
}

fun DebtWithRepayments.toDebt(): Debt {
    return Debt(
        id = debt.id,
        personName = debt.personName,
        type = debt.type,
        amountPaise = debt.amountPaise,
        date = debt.date,
        note = debt.note,
        status = debt.status,
        repayments = repayments.map { it.toDebtRepayment() }
    )
}

fun Debt.toEntity(): DebtEntity {
    return DebtEntity(
        id = id,
        personName = personName,
        type = type,
        amountPaise = amountPaise,
        date = date,
        note = note,
        status = status
    )
}
