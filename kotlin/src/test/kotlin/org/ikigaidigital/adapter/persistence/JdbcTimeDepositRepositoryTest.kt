package org.ikigaidigital.adapter.persistence

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TestcontainersConfiguration
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.Withdrawal
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.simple.JdbcClient
import java.math.BigDecimal
import java.time.LocalDate

@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration::class, JdbcTimeDepositRepository::class)
class JdbcTimeDepositRepositoryTest {

    @Autowired
    lateinit var repository: JdbcTimeDepositRepository

    @Autowired
    lateinit var jdbcClient: JdbcClient

    @BeforeEach
    fun cleanTables() {
        jdbcClient.sql("""DELETE FROM "withdrawals"""").update()
        jdbcClient.sql("""DELETE FROM "timeDeposits"""").update()
    }

    @Test
    fun `findAll returns deposits ordered by id with their withdrawals`() {
        insertDeposit(2, "premium", "5000.00", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 1))
        insertDeposit(1, "basic", "1000.50", LocalDate.of(2023, 6, 1), null)
        insertWithdrawal(10, 2, "300.00", LocalDate.of(2024, 5, 1))
        insertWithdrawal(11, 2, "200.00", LocalDate.of(2024, 4, 1))

        val result = repository.findAll()

        assertThat(result.map { it.deposit }).containsExactly(
            TimeDeposit(1, "basic", 1000.5, LocalDate.of(2023, 6, 1), null),
            TimeDeposit(2, "premium", 5000.0, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 1)),
        )
        assertThat(result[0].withdrawals).isEmpty()
        assertThat(result[1].withdrawals).containsExactly(
            Withdrawal(11, BigDecimal("200.00"), LocalDate.of(2024, 4, 1)),
            Withdrawal(10, BigDecimal("300.00"), LocalDate.of(2024, 5, 1)),
        )
    }

    @Test
    fun `updateBalances stores the balance in cents and the last interest date`() {
        insertDeposit(1, "student", "10050.06", LocalDate.of(2024, 1, 1), null)
        val deposit = repository.findAllForUpdate().single()

        deposit.balance = 10075.189999999999
        deposit.lastInterestAppliedDate = LocalDate.of(2024, 4, 1)
        repository.updateBalances(listOf(deposit))

        val stored = jdbcClient
            .sql("""SELECT "balance", "lastInterestAppliedDate" FROM "timeDeposits" WHERE "id" = 1""")
            .query { rs, _ -> rs.getBigDecimal("balance") to rs.getObject("lastInterestAppliedDate", LocalDate::class.java) }
            .single()
        assertThat(stored).isEqualTo(BigDecimal("10075.19") to LocalDate.of(2024, 4, 1))
    }

    private fun insertDeposit(id: Int, planType: String, balance: String, openedDate: LocalDate, lastInterestAppliedDate: LocalDate?) {
        jdbcClient.sql(
            """
            INSERT INTO "timeDeposits" ("id", "planType", "balance", "openedDate", "lastInterestAppliedDate")
            VALUES (?, ?, ?, ?, ?)
            """,
        ).params(id, planType, BigDecimal(balance), openedDate, lastInterestAppliedDate).update()
    }

    private fun insertWithdrawal(id: Int, timeDepositId: Int, amount: String, date: LocalDate) {
        jdbcClient.sql("""INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES (?, ?, ?, ?)""")
            .params(id, timeDepositId, BigDecimal(amount), date)
            .update()
    }
}
