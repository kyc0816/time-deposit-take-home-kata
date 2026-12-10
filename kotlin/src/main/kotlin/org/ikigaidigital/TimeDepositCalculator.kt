package org.ikigaidigital

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class TimeDepositCalculator(
    private val interestRules: Map<String, InterestRule> = InterestRules.DEFAULT,
) {
    fun updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate) {
        for (deposit in xs) {
            val interest = monthlyInterest(deposit, asOfDate)
            deposit.balance += BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).toDouble()
            if (interest > 0) deposit.lastInterestAppliedDate = asOfDate
        }
    }

    private fun monthlyInterest(deposit: TimeDeposit, asOfDate: LocalDate): Double {
        val ageInDays = ChronoUnit.DAYS.between(deposit.openedDate, asOfDate)
        if (ageInDays <= MIN_AGE_IN_DAYS) return 0.0
        val rule = interestRules[deposit.planType] ?: return 0.0
        return rule.monthlyInterest(deposit, ageInDays)
    }

    private companion object {
        const val MIN_AGE_IN_DAYS = 30L
    }
}
