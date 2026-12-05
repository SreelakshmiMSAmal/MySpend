package com.sreelakshmims.myspend.domain.model

enum class DebtStatus {
    ACTIVE,         // Money is still owed
    PARTIALLY_PAID, // Some money has been repaid
    SETTLED,        // The entire debt has been repaid
    FORGIVEN,       // Decided not to collect / forgiven by lender
    IGNORED         // Written off / intentionally ignored
}
