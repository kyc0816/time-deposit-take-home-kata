package org.ikigaidigital.adapter.web

import org.ikigaidigital.TimeDepositWithWithdrawals
import org.ikigaidigital.Withdrawal
import org.ikigaidigital.toMoney
import java.math.BigDecimal
import java.time.LocalDate

data class TimeDepositResponse(
    val id: Int,
    val planType: String,
    val balance: BigDecimal,
    val openedDate: LocalDate,
    val lastInterestAppliedDate: LocalDate?,
    val withdrawals: List<WithdrawalResponse>,
) {
    companion object {
        fun from(source: TimeDepositWithWithdrawals) = with(source.deposit) {
            TimeDepositResponse(
                id = id,
                planType = planType,
                balance = balance.toMoney(),
                openedDate = openedDate,
                lastInterestAppliedDate = lastInterestAppliedDate,
                withdrawals = source.withdrawals.map(WithdrawalResponse::from),
            )
        }
    }
}

data class WithdrawalResponse(
    val id: Int,
    val amount: BigDecimal,
    val date: LocalDate,
) {
    companion object {
        fun from(withdrawal: Withdrawal) = WithdrawalResponse(withdrawal.id, withdrawal.amount, withdrawal.date)
    }
}
