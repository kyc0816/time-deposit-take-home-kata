package org.ikigaidigital.application

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositWithWithdrawals

interface TimeDepositRepository {
    fun findAll(): List<TimeDepositWithWithdrawals>

    /** Locks the rows until the surrounding transaction ends. */
    fun findAllForUpdate(): List<TimeDeposit>

    fun updateBalances(deposits: List<TimeDeposit>)
}
