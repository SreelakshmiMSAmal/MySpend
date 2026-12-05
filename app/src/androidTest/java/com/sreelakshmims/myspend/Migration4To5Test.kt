package com.sreelakshmims.myspend

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sreelakshmims.myspend.data.local.MySpendDatabase
import com.sreelakshmims.myspend.data.local.entity.DebtEntity
import com.sreelakshmims.myspend.data.local.entity.DebtRepaymentEntity
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.model.DebtType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration4To5Test {

    private lateinit var db: MySpendDatabase

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, MySpendDatabase::class.java)
            .addMigrations(
                MySpendDatabase.MIGRATION_1_2,
                MySpendDatabase.MIGRATION_2_3,
                MySpendDatabase.MIGRATION_3_4,
                MySpendDatabase.MIGRATION_4_5
            )
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun databaseV5_supportsDebtsAndRepayments() = runBlocking {
        val debtDao = db.debtDao
        val debtEntity = DebtEntity(
            personName = "Arun",
            type = DebtType.LENT,
            amountPaise = 500000,
            date = System.currentTimeMillis(),
            note = "Test loan",
            status = DebtStatus.ACTIVE
        )
        val debtId = debtDao.insertDebt(debtEntity)

        val repaymentEntity = DebtRepaymentEntity(
            debtId = debtId,
            amountPaise = 200000,
            repaymentDate = System.currentTimeMillis(),
            note = "First installment"
        )
        debtDao.insertRepayment(repaymentEntity)

        val debts = debtDao.getAllDebtsWithRepayments().first()
        assertEquals(1, debts.size)
        val fetchedDebt = debts.first()
        assertEquals("Arun", fetchedDebt.debt.personName)
        assertEquals(500000L, fetchedDebt.debt.amountPaise)
        assertEquals(1, fetchedDebt.repayments.size)
        assertEquals(200000L, fetchedDebt.repayments.first().amountPaise)
    }
}
