package org.ikigaidigital

/**
 * Calculates one month of (unrounded) interest for a deposit of a given plan.
 * Only called once the deposit is older than the minimum age that applies to every plan.
 */
fun interface InterestRule {
    fun monthlyInterest(deposit: TimeDeposit, ageInDays: Long): Double
}

object InterestRules {
    val DEFAULT: Map<String, InterestRule> = mapOf(
        "basic" to InterestRule { deposit, _ -> deposit.balance * 0.01 / 12 },
        "student" to InterestRule { deposit, ageInDays ->
            if (ageInDays < 366) deposit.balance * 0.03 / 12 else 0.0
        },
        "premium" to InterestRule { deposit, ageInDays ->
            if (ageInDays > 45) deposit.balance * 0.05 / 12 else 0.0
        },
    )
}
