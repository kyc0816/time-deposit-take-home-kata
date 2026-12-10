package org.ikigaidigital

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import java.time.Clock

@SpringBootApplication
class TimeDepositApplication {

    @Bean
    fun timeDepositCalculator() = TimeDepositCalculator()

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}

fun main(args: Array<String>) {
    runApplication<TimeDepositApplication>(*args)
}
