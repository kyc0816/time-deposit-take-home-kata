package org.ikigaidigital.adapter.persistence

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositWithWithdrawals
import org.ikigaidigital.Withdrawal
import org.ikigaidigital.application.TimeDepositRepository
import org.ikigaidigital.toMoney
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.LocalDate

@Repository
class JdbcTimeDepositRepository(private val jdbcClient: JdbcClient) : TimeDepositRepository {

    override fun findAll(): List<TimeDepositWithWithdrawals> {
        val deposits = jdbcClient.sql(SELECT_DEPOSITS).query { rs, _ -> rs.toTimeDeposit() }.list()
        val withdrawalsByDepositId = jdbcClient.sql(SELECT_WITHDRAWALS)
            .query { rs, _ -> rs.getInt("timeDepositId") to rs.toWithdrawal() }
            .list()
            .groupBy({ it.first }, { it.second })

        return deposits.map { TimeDepositWithWithdrawals(it, withdrawalsByDepositId[it.id].orEmpty()) }
    }

    override fun findAllForUpdate(): List<TimeDeposit> =
        jdbcClient.sql("$SELECT_DEPOSITS FOR UPDATE").query { rs, _ -> rs.toTimeDeposit() }.list()

    override fun updateBalances(deposits: List<TimeDeposit>) {
        deposits.forEach { deposit ->
            jdbcClient.sql(
                """
                UPDATE "timeDeposits"
                SET "balance" = :balance, "lastInterestAppliedDate" = :lastInterestAppliedDate
                WHERE "id" = :id
                """,
            )
                .param("balance", deposit.balance.toMoney())
                .param("lastInterestAppliedDate", deposit.lastInterestAppliedDate)
                .param("id", deposit.id)
                .update()
        }
    }

    private fun ResultSet.toTimeDeposit() = TimeDeposit(
        id = getInt("id"),
        planType = getString("planType"),
        balance = getBigDecimal("balance").toDouble(),
        openedDate = getObject("openedDate", LocalDate::class.java),
        lastInterestAppliedDate = getObject("lastInterestAppliedDate", LocalDate::class.java),
    )

    private fun ResultSet.toWithdrawal() = Withdrawal(
        id = getInt("id"),
        amount = getBigDecimal("amount"),
        date = getObject("date", LocalDate::class.java),
    )

    private companion object {
        const val SELECT_DEPOSITS = """
            SELECT "id", "planType", "balance", "openedDate", "lastInterestAppliedDate"
            FROM "timeDeposits"
            ORDER BY "id"
        """
        const val SELECT_WITHDRAWALS = """
            SELECT "id", "timeDepositId", "amount", "date"
            FROM "withdrawals"
            ORDER BY "date", "id"
        """
    }
}
