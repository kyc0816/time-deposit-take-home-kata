package org.ikigaidigital.adapter.web

import org.ikigaidigital.DatabaseFixture
import org.ikigaidigital.TestcontainersConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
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
}
