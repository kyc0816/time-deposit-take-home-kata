package org.ikigaidigital

import org.springframework.jdbc.core.simple.JdbcClient
import java.math.BigDecimal
import java.time.LocalDate

class DatabaseFixture(private val jdbcClient: JdbcClient) {

    fun clean() {
        jdbcClient.sql("""DELETE FROM "withdrawals"""").update()
        jdbcClient.sql("""DELETE FROM "timeDeposits"""").update()
    }

    fun insertDeposit(
        id: Int,
        planType: String,
        balance: String,
        openedDate: LocalDate,
        lastInterestAppliedDate: LocalDate? = null,
    ) {
        jdbcClient.sql(
            """
            INSERT INTO "timeDeposits" ("id", "planType", "balance", "openedDate", "lastInterestAppliedDate")
            VALUES (?, ?, ?, ?, ?)
            """,
        ).params(id, planType, BigDecimal(balance), openedDate, lastInterestAppliedDate).update()
    }

    fun insertWithdrawal(id: Int, timeDepositId: Int, amount: String, date: LocalDate) {
        jdbcClient.sql("""INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES (?, ?, ?, ?)""")
            .params(id, timeDepositId, BigDecimal(amount), date)
            .update()
    }
}
