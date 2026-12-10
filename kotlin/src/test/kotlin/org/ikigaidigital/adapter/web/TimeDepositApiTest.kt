package org.ikigaidigital.adapter.web

import org.hamcrest.Matchers.aMapWithSize
import org.ikigaidigital.DatabaseFixture
import org.ikigaidigital.TestcontainersConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class, TimeDepositApiTest.FixedClock::class)
class TimeDepositApiTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var jdbcClient: JdbcClient

    private val db by lazy { DatabaseFixture(jdbcClient) }

    @BeforeEach
    fun setUp() {
        db.clean()
    }

    @Test
    fun `GET time-deposits returns every deposit with its withdrawals`() {
        db.insertDeposit(1, "basic", "1000.50", LocalDate.of(2023, 6, 1))
        db.insertDeposit(2, "premium", "5000.00", LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 1))
        db.insertWithdrawal(10, 2, "300.00", LocalDate.of(2024, 5, 1))

        mockMvc.get("/time-deposits").andExpect {
            status { isOk() }
            content {
                json(
                    """
                    [
                      {"id": 1, "planType": "basic", "balance": 1000.50, "openedDate": "2023-06-01",
                       "lastInterestAppliedDate": null, "withdrawals": []},
                      {"id": 2, "planType": "premium", "balance": 5000.00, "openedDate": "2024-01-01",
                       "lastInterestAppliedDate": "2024-03-01",
                       "withdrawals": [{"id": 10, "amount": 300.00, "date": "2024-05-01"}]}
                    ]
                    """,
                    strict = true,
                )
            }
        }
    }

    @Test
    fun `POST balance-updates applies interest for the given date and saves it`() {
        db.insertDeposit(1, "basic", "1000.00", LocalDate.of(2024, 1, 1))
        db.insertDeposit(2, "student", "1000.00", LocalDate.of(2024, 1, 1))
        db.insertDeposit(3, "premium", "1000.00", LocalDate.of(2024, 1, 1))
        db.insertDeposit(4, "premium", "1000.00", LocalDate.of(2024, 1, 20))
        db.insertDeposit(5, "gold", "1000.00", LocalDate.of(2024, 1, 1))
        db.insertWithdrawal(10, 1, "50.00", LocalDate.of(2024, 1, 15))

        val expected = """
            [
              {"id": 1, "balance": 1000.83, "lastInterestAppliedDate": "2024-02-16",
               "withdrawals": [{"id": 10, "amount": 50.00, "date": "2024-01-15"}]},
              {"id": 2, "balance": 1002.50, "lastInterestAppliedDate": "2024-02-16"},
              {"id": 3, "balance": 1004.17, "lastInterestAppliedDate": "2024-02-16"},
              {"id": 4, "balance": 1000.00, "lastInterestAppliedDate": null},
              {"id": 5, "balance": 1000.00, "lastInterestAppliedDate": null}
            ]
        """

        mockMvc.post("/time-deposits/balance-updates?date=2024-02-16").andExpect {
            status { isOk() }
            content { json(expected) }
        }
        mockMvc.get("/time-deposits").andExpect {
            content { json(expected) }
        }
    }

    @Test
    fun `POST balance-updates without a date uses today`() {
        db.insertDeposit(1, "premium", "1000.00", LocalDate.of(2024, 1, 1))

        mockMvc.post("/time-deposits/balance-updates").andExpect {
            status { isOk() }
            content { json("""[{"id": 1, "balance": 1004.17, "lastInterestAppliedDate": "2024-02-16"}]""") }
        }
    }

    @Test
    fun `POST balance-updates is not idempotent, each call adds another month`() {
        db.insertDeposit(1, "premium", "10000.00", LocalDate.of(2024, 1, 1))

        mockMvc.post("/time-deposits/balance-updates?date=2024-02-16")
        mockMvc.post("/time-deposits/balance-updates?date=2024-02-16").andExpect {
            content { json("""[{"id": 1, "balance": 10083.51}]""") }
        }
    }

    @Test
    fun `exactly two endpoints are exposed`() {
        mockMvc.get("/v3/api-docs").andExpect {
            status { isOk() }
            jsonPath("$.paths", aMapWithSize<String, Any>(2))
            jsonPath("$.paths['/time-deposits']", aMapWithSize<String, Any>(1))
            jsonPath("$.paths['/time-deposits'].get") { exists() }
            jsonPath("$.paths['/time-deposits/balance-updates']", aMapWithSize<String, Any>(1))
            jsonPath("$.paths['/time-deposits/balance-updates'].post") { exists() }
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    class FixedClock {
        @Bean
        @Primary
        fun fixedClock(): Clock = Clock.fixed(LocalDate.of(2024, 2, 16).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    }
}
