package org.ikigaidigital.adapter.web

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.ikigaidigital.application.TimeDepositService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/time-deposits")
@Tag(name = "Time deposits")
class TimeDepositController(private val service: TimeDepositService) {

    @GetMapping
    @Operation(summary = "Get all time deposits with their withdrawals")
    fun getAll(): List<TimeDepositResponse> = service.getAll().map(TimeDepositResponse::from)

    @PostMapping("/balance-updates")
    @Operation(
        summary = "Update the balances of all time deposits",
        description = "Runs the interest calculation once for every deposit and returns the updated deposits. " +
            "Each call adds one month of interest.",
    )
    fun updateBalances(
        @Parameter(description = "As-of date (yyyy-MM-dd). Defaults to today (UTC).", example = "2024-02-16")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        date: LocalDate?,
    ): List<TimeDepositResponse> = service.updateBalances(date).map(TimeDepositResponse::from)
}
