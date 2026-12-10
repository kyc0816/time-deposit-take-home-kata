package org.ikigaidigital.application

import org.ikigaidigital.TimeDepositWithWithdrawals
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TimeDepositService(private val repository: TimeDepositRepository) {

    @Transactional(readOnly = true)
    fun getAll(): List<TimeDepositWithWithdrawals> = repository.findAll()
}
