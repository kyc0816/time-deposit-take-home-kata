package org.ikigaidigital.adapter.web

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.ikigaidigital.application.TimeDepositService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/time-deposits")
@Tag(name = "Time deposits")
class TimeDepositController(private val service: TimeDepositService) {

    @GetMapping
    @Operation(summary = "Get all time deposits with their withdrawals")
    fun getAll(): List<TimeDepositResponse> = service.getAll().map(TimeDepositResponse::from)
}
