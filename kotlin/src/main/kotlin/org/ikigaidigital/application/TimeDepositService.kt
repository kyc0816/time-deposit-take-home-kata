package org.ikigaidigital.application

import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.TimeDepositWithWithdrawals
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.LocalDate

@Service
class TimeDepositService(
    private val repository: TimeDepositRepository,
    private val calculator: TimeDepositCalculator,
    private val clock: Clock,
) {

    @Transactional(readOnly = true)
    fun getAll(): List<TimeDepositWithWithdrawals> = repository.findAll()

    @Transactional
    fun updateBalances(asOfDate: LocalDate?): List<TimeDepositWithWithdrawals> {
        val deposits = repository.findAllForUpdate()
        calculator.updateBalance(deposits, asOfDate ?: LocalDate.now(clock))
        repository.updateBalances(deposits)
        return repository.findAll()
    }
}
