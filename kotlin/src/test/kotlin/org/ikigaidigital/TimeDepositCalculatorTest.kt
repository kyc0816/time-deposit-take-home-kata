package org.ikigaidigital

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.time.LocalDate

// Characterization tests: the expected values were taken from running the Java reference
// calculator with the same inputs (the Kotlin port gives the same numbers).
// Deposits are opened on 2024-01-01 unless stated otherwise.
class TimeDepositCalculatorTest {

    private val calculator = TimeDepositCalculator()
    private val opened: LocalDate = LocalDate.of(2024, 1, 1)

    private fun applyOnce(planType: String, balance: Double, asOfDate: LocalDate): TimeDeposit {
        val deposit = TimeDeposit(1, planType, balance, opened)
        calculator.updateBalance(listOf(deposit), asOfDate)
        return deposit
    }

    @Nested
    inner class AgeBoundaries {

        @ParameterizedTest(name = "{0} age {1} days -> {3}")
        @CsvSource(
            nullValues = ["null"],
            value = [
                "basic,   -1, 2023-12-31, 1000.0,  null",
                "basic,    0, 2024-01-01, 1000.0,  null",
                "basic,   30, 2024-01-31, 1000.0,  null",
                "basic,   31, 2024-02-01, 1000.83, 2024-02-01",
                "basic,  366, 2025-01-01, 1000.83, 2025-01-01",

                "student, 30, 2024-01-31, 1000.0,  null",
                "student, 31, 2024-02-01, 1002.5,  2024-02-01",
                "student, 365, 2024-12-31, 1002.5, 2024-12-31",
                "student, 366, 2025-01-01, 1000.0, null",

                "premium, 30, 2024-01-31, 1000.0,  null",
                "premium, 31, 2024-02-01, 1000.0,  null",
                "premium, 45, 2024-02-15, 1000.0,  null",
                "premium, 46, 2024-02-16, 1004.17, 2024-02-16",
                "premium, 366, 2025-01-01, 1004.17, 2025-01-01",
            ],
        )
        fun `interest starts and stops at the plan's age boundaries`(
            planType: String,
            @Suppress("UNUSED_PARAMETER") ageInDays: Int,
            asOfDate: LocalDate,
            expectedBalance: Double,
            expectedLastInterestAppliedDate: LocalDate?,
        ) {
            val deposit = applyOnce(planType, 1000.00, asOfDate)

            assertThat(deposit.balance).isEqualTo(expectedBalance)
            assertThat(deposit.lastInterestAppliedDate).isEqualTo(expectedLastInterestAppliedDate)
        }
    }

    @Nested
    inner class Rounding {

        @ParameterizedTest(name = "{0} {1} -> {3}")
        @CsvSource(
            "basic,   150.00, 2024-02-01, 150.13",
            "student,  50.00, 2024-02-01,  50.13",
            "premium,  30.00, 2024-02-16,  30.13",
        )
        fun `an interest of exactly 0_125 rounds half-up to 0_13`(
            planType: String,
            balance: Double,
            asOfDate: LocalDate,
            expectedBalance: Double,
        ) {
            assertThat(applyOnce(planType, balance, asOfDate).balance).isEqualTo(expectedBalance)
        }

        @ParameterizedTest(name = "{0} {1} -> {3}")
        @CsvSource(
            "basic,   18.00, 2024-02-01, 18.01",
            "premium, 18.00, 2024-02-16, 18.07",
        )
        fun `rounding uses the binary double value, so a decimal half just below it rounds down`(
            planType: String,
            balance: Double,
            asOfDate: LocalDate,
            expectedBalance: Double,
        ) {
            assertThat(applyOnce(planType, balance, asOfDate).balance).isEqualTo(expectedBalance)
        }

        @ParameterizedTest(name = "{0} 1234567.00 -> {2}")
        @CsvSource(
            "basic,   2024-02-01, 1235595.81",
            "student, 2024-02-01, 1237653.42",
            "premium, 2024-02-16, 1239711.03",
        )
        fun `large balances earn one month of interest rounded to cents`(
            planType: String,
            asOfDate: LocalDate,
            expectedBalance: Double,
        ) {
            assertThat(applyOnce(planType, 1234567.00, asOfDate).balance).isEqualTo(expectedBalance)
        }
    }

    @Nested
    inner class UnknownPlanTypes {

        @ParameterizedTest(name = "\"{0}\" earns nothing")
        @ValueSource(strings = ["gold", "Basic", "PREMIUM", ""])
        fun `unknown or differently cased plan types earn nothing`(planType: String) {
            val deposit = applyOnce(planType, 1000.00, LocalDate.of(2024, 2, 16))

            assertThat(deposit.balance).isEqualTo(1000.0)
            assertThat(deposit.lastInterestAppliedDate).isNull()
        }
    }

    @Nested
    inner class LastInterestAppliedDate {

        @Test
        fun `is recorded when interest is positive even if it rounds to zero cents`() {
            val deposit = applyOnce("basic", 0.01, LocalDate.of(2024, 2, 1))

            assertThat(deposit.balance).isEqualTo(0.01)
            assertThat(deposit.lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 1))
        }

        @Test
        fun `is not recorded for a zero balance`() {
            val deposit = applyOnce("basic", 0.0, LocalDate.of(2024, 2, 1))

            assertThat(deposit.balance).isEqualTo(0.0)
            assertThat(deposit.lastInterestAppliedDate).isNull()
        }

        @Test
        fun `is not recorded for a negative balance although negative interest is still added`() {
            val deposit = applyOnce("basic", -1000.00, LocalDate.of(2024, 2, 1))

            assertThat(deposit.balance).isEqualTo(-1000.83)
            assertThat(deposit.lastInterestAppliedDate).isNull()
        }

        @Test
        fun `keeps its previous value when no interest is earned`() {
            val previous = LocalDate.of(2023, 12, 1)
            val deposit = TimeDeposit(1, "premium", 1000.00, opened, previous)

            calculator.updateBalance(listOf(deposit), LocalDate.of(2024, 2, 15))

            assertThat(deposit.balance).isEqualTo(1000.0)
            assertThat(deposit.lastInterestAppliedDate).isEqualTo(previous)
        }

        @Test
        fun `is never read back, so it does not prevent applying interest again`() {
            val deposit = TimeDeposit(1, "premium", 10000.00, opened, LocalDate.of(2024, 2, 16))

            calculator.updateBalance(listOf(deposit), LocalDate.of(2024, 2, 16))

            assertThat(deposit.balance).isEqualTo(10041.67)
        }
    }

    @Nested
    inner class RepeatedAndBatchRuns {

        @Test
        fun `each call adds another month of interest, even for the same as-of date`() {
            val deposit = TimeDeposit(1, "premium", 10000.00, opened)
            val asOfDate = LocalDate.of(2024, 2, 16)

            calculator.updateBalance(listOf(deposit), asOfDate)
            assertThat(deposit.balance).isEqualTo(10041.67)

            calculator.updateBalance(listOf(deposit), asOfDate)
            assertThat(deposit.balance).isEqualTo(10083.51)
            assertThat(deposit.lastInterestAppliedDate).isEqualTo(asOfDate)
        }

        @Test
        fun `monthly runs compound on the double balance and student interest stops after a year`() {
            val deposit = TimeDeposit(1, "student", 10000.00, opened)
            val balances = (1..13L).map { month ->
                calculator.updateBalance(listOf(deposit), opened.plusMonths(month))
                deposit.balance
            }

            assertThat(balances).containsExactly(
                10025.0,
                10050.06,
                10075.189999999999,
                10100.38,
                10125.63,
                10150.939999999999,
                10176.319999999998,
                10201.759999999998,
                10227.259999999998,
                10252.829999999998,
                10278.459999999997,
                10278.459999999997,
                10278.459999999997,
            )
            assertThat(deposit.lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 12, 1))
        }

        @Test
        fun `updates every deposit in the list independently and in place`() {
            val deposits = listOf(
                TimeDeposit(1, "basic", 1000.00, opened),
                TimeDeposit(2, "student", 1000.00, opened),
                TimeDeposit(3, "premium", 1000.00, opened),
                TimeDeposit(4, "gold", 1000.00, opened),
                TimeDeposit(5, "premium", 1000.00, LocalDate.of(2024, 1, 20)),
            )

            calculator.updateBalance(deposits, LocalDate.of(2024, 2, 16))

            assertThat(deposits.map { it.balance })
                .containsExactly(1000.83, 1002.5, 1004.17, 1000.0, 1000.0)
            assertThat(deposits.map { it.lastInterestAppliedDate }).containsExactly(
                LocalDate.of(2024, 2, 16),
                LocalDate.of(2024, 2, 16),
                LocalDate.of(2024, 2, 16),
                null,
                null,
            )
        }

        @Test
        fun `an empty list is a no-op`() {
            calculator.updateBalance(emptyList(), LocalDate.of(2024, 2, 16))
        }
    }

    @Nested
    inner class CustomRules {

        @Test
        fun `a new plan can be added without changing the calculator`() {
            val rules = InterestRules.DEFAULT + ("gold" to InterestRule { deposit, _ -> deposit.balance * 0.12 / 12 })
            val gold = TimeDeposit(1, "gold", 1000.00, opened)
            val basic = TimeDeposit(2, "basic", 1000.00, opened)

            TimeDepositCalculator(rules).updateBalance(listOf(gold, basic), LocalDate.of(2024, 2, 1))

            assertThat(gold.balance).isEqualTo(1010.0)
            assertThat(gold.lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 1))
            assertThat(basic.balance).isEqualTo(1000.83)
        }

        @Test
        fun `the 30 day minimum age also applies to custom plans`() {
            val rules = mapOf("gold" to InterestRule { deposit, _ -> deposit.balance * 0.12 / 12 })
            val gold = TimeDeposit(1, "gold", 1000.00, opened)

            TimeDepositCalculator(rules).updateBalance(listOf(gold), LocalDate.of(2024, 1, 31))

            assertThat(gold.balance).isEqualTo(1000.0)
            assertThat(gold.lastInterestAppliedDate).isNull()
        }
    }
}
